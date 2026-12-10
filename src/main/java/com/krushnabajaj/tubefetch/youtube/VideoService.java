package com.krushnabajaj.tubefetch.youtube;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.krushnabajaj.tubefetch.insights.ChannelReport;
import com.krushnabajaj.tubefetch.insights.HashtagReport;
import com.krushnabajaj.tubefetch.insights.SearchQuota;

/**
 * Looks up videos, charts, channels and hashtags. Every result is cached, which
 * keeps repeat visits instant and saves the API's daily quota.
 */
@Service
public class VideoService {

	private final YouTubeClient client;
	private final SearchQuota searchQuota;
	private final Clock clock;
	/** Hashtag searches are expensive, so they are kept longer than everything else. */
	private final Cache<String, HashtagReport> hashtags = Caffeine.newBuilder()
		.maximumSize(300).expireAfterWrite(Duration.ofHours(6)).recordStats().build();

	public VideoService(YouTubeClient client, SearchQuota searchQuota, Clock clock) {
		this.client = client;
		this.searchQuota = searchQuota;
		this.clock = clock;
	}

	@Cacheable(cacheNames = "videos")
	public Video byId(String id) {
		return client.findVideo(id).orElseThrow(() -> new VideoNotFoundException(id));
	}

	@Cacheable(cacheNames = "trending", key = "#region + ':' + #categoryId")
	public List<Video> trending(String region, String categoryId) {
		return client.trending(region, categoryId, 12);
	}

	@Cacheable(cacheNames = "channels")
	public Channel channel(String channelId) {
		return client.findChannel(channelId).orElse(null);
	}

	/** The channel's newest uploads, without the video being viewed. */
	@Cacheable(cacheNames = "uploads", key = "#channel.id() + ':' + #excludeId")
	public List<Video> moreFromChannel(Channel channel, String excludeId) {
		if (channel == null || channel.uploadsPlaylistId() == null) return List.of();
		List<String> ids = client.latestUploadIds(channel.uploadsPlaylistId(), 7).stream()
			.filter(id -> !id.equals(excludeId))
			.limit(6)
			.toList();
		return client.findVideos(ids);
	}

	/** The channel and its 20 newest uploads: 3 quota units. */
	@Cacheable(cacheNames = "channelReports", key = "#ref.key()")
	public ChannelReport channelReport(ChannelRef ref) {
		Channel channel = client.findChannel(ref).orElseThrow(ChannelNotFoundException::new);
		List<Video> uploads = channel.uploadsPlaylistId() == null ? List.of()
				: client.findVideos(client.latestUploadIds(channel.uploadsPlaylistId(), 20));
		return ChannelReport.of(channel, uploads, clock.instant());
	}

	/** The top 25 results for a hashtag: 101 quota units, capped per day and cached for 6 hours. */
	public HashtagReport hashtag(String tag) {
		HashtagReport cached = hashtags.getIfPresent(tag);
		if (cached != null) return cached;
		searchQuota.take();
		List<Video> videos = client.findVideos(client.searchVideoIds("#" + tag, 25));
		HashtagReport report = HashtagReport.of(tag, videos, clock.instant());
		hashtags.put(tag, report);
		return report;
	}
}
