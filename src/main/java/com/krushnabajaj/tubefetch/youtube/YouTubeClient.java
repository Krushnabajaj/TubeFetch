package com.krushnabajaj.tubefetch.youtube;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;

import com.krushnabajaj.tubefetch.config.YouTubeProperties;

/**
 * Calls the YouTube Data API v3. The API key travels in the X-Goog-Api-Key
 * header, so it never appears in a URL, a log line or an error. Every call
 * here costs 1 unit of the API's daily quota, except search, which costs 100.
 */
@Component
public class YouTubeClient {

	private static final Logger log = LoggerFactory.getLogger(YouTubeClient.class);
	private static final String VIDEO_PARTS = "snippet,statistics,contentDetails";

	private final RestClient http;
	private final YouTubeProperties props;

	public YouTubeClient(RestClient youTubeRestClient, YouTubeProperties props) {
		this.http = youTubeRestClient;
		this.props = props;
	}

	public Optional<Video> findVideo(String videoId) {
		return findVideos(List.of(videoId)).stream().findFirst();
	}

	/** Up to 50 videos in one call, in the order the ids were given. */
	public List<Video> findVideos(List<String> ids) {
		if (ids.isEmpty()) return List.of();
		VideoListResponse body = get("videos " + ids.getFirst(), uri -> uri.path("/videos")
			.queryParam("part", VIDEO_PARTS)
			.queryParam("id", String.join(",", ids))
			.build(), VideoListResponse.class);
		return videos(body).stream().sorted(Comparator.comparingInt(v -> ids.indexOf(v.id()))).toList();
	}

	/** YouTube's "most popular" chart for a country, optionally for one category. */
	public List<Video> trending(String regionCode, String categoryId, int max) {
		VideoListResponse body = get("trending " + regionCode, uri -> {
			uri.path("/videos")
				.queryParam("part", VIDEO_PARTS)
				.queryParam("chart", "mostPopular")
				.queryParam("regionCode", regionCode)
				.queryParam("maxResults", max);
			if (categoryId != null) uri.queryParam("videoCategoryId", categoryId);
			return uri.build();
		}, VideoListResponse.class);
		return videos(body);
	}

	public Optional<Channel> findChannel(String channelId) {
		return findChannel(new ChannelRef(ChannelRef.Kind.ID, channelId));
	}

	public Optional<Channel> findChannel(ChannelRef ref) {
		ChannelListResponse body = get("channel " + ref.key(), uri -> uri.path("/channels")
			.queryParam("part", "snippet,statistics,contentDetails")
			.queryParam(switch (ref.kind()) {
				case ID -> "id";
				case HANDLE -> "forHandle";
				case USERNAME -> "forUsername";
			}, ref.value())
			.build(), ChannelListResponse.class);
		if (body == null || body.items() == null || body.items().isEmpty()) return Optional.empty();
		return Optional.of(body.items().getFirst().toChannel());
	}

	/** Ids of the most relevant videos for a search. Costs 100 quota units, so callers cap and cache it. */
	public List<String> searchVideoIds(String query, int max) {
		SearchResponse body = get("search", uri -> uri.path("/search")
			.queryParam("part", "id")
			.queryParam("type", "video")
			.queryParam("order", "relevance")
			.queryParam("maxResults", max)
			.queryParam("q", query)
			.build(), SearchResponse.class);
		if (body == null || body.items() == null) return List.of();
		return body.items().stream()
			.map(i -> i.id() == null ? null : i.id().videoId())
			.filter(id -> id != null)
			.distinct()
			.toList();
	}

	/** Ids of the newest uploads in a channel's uploads playlist. */
	public List<String> latestUploadIds(String uploadsPlaylistId, int max) {
		ChannelListResponse.PlaylistItems body = get("uploads " + uploadsPlaylistId, uri -> uri.path("/playlistItems")
			.queryParam("part", "contentDetails")
			.queryParam("playlistId", uploadsPlaylistId)
			.queryParam("maxResults", max)
			.build(), ChannelListResponse.PlaylistItems.class);
		if (body == null || body.items() == null) return List.of();
		return body.items().stream()
			.map(i -> i.contentDetails() == null ? null : i.contentDetails().videoId())
			.filter(id -> id != null)
			.toList();
	}

	private static List<Video> videos(VideoListResponse body) {
		if (body == null || body.items() == null) return List.of();
		return body.items().stream().map(VideoListResponse.Item::toVideo).toList();
	}

	private <T> T get(String what, Function<UriBuilder, java.net.URI> uri, Class<T> type) {
		if (!props.hasApiKey()) {
			throw new YouTubeUnavailableException("This server has no YouTube API key set up yet.");
		}
		try {
			return http.get().uri(uri).header("X-Goog-Api-Key", props.apiKey()).retrieve().body(type);
		}
		catch (HttpStatusCodeException e) {
			log.warn("YouTube API answered {} for {}", e.getStatusCode().value(), what);
			throw new YouTubeUnavailableException(e.getStatusCode().value() == 403
					? "YouTube refused the request. The daily quota may be used up; try again tomorrow."
					: "YouTube returned an error. Try again in a minute.");
		}
		catch (RestClientException e) {
			log.warn("YouTube API call failed for {}: {}", what, e.getClass().getSimpleName());
			throw new YouTubeUnavailableException("YouTube did not answer in time. Try again in a minute.");
		}
	}
}
