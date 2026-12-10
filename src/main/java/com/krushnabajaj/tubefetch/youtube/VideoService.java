package com.krushnabajaj.tubefetch.youtube;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Looks up videos, charts and channels. Every result is cached for a few
 * minutes, which keeps repeat visits instant and saves the API's daily quota.
 */
@Service
public class VideoService {

	private final YouTubeClient client;

	public VideoService(YouTubeClient client) {
		this.client = client;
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
}
