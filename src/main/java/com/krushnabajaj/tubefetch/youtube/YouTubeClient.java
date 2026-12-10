package com.krushnabajaj.tubefetch.youtube;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.krushnabajaj.tubefetch.config.YouTubeProperties;

/**
 * Calls the YouTube Data API v3 "videos" endpoint. The API key travels in the
 * X-Goog-Api-Key header, so it never appears in a URL, a log line or an error.
 */
@Component
public class YouTubeClient {

	private static final Logger log = LoggerFactory.getLogger(YouTubeClient.class);

	private final RestClient http;
	private final YouTubeProperties props;

	public YouTubeClient(RestClient youTubeRestClient, YouTubeProperties props) {
		this.http = youTubeRestClient;
		this.props = props;
	}

	public Optional<Video> findVideo(String videoId) {
		if (!props.hasApiKey()) {
			throw new YouTubeUnavailableException("This server has no YouTube API key set up yet.");
		}
		VideoListResponse body;
		try {
			body = http.get()
				.uri(uri -> uri.path("/videos")
					.queryParam("part", "snippet,statistics,contentDetails")
					.queryParam("id", videoId)
					.build())
				.header("X-Goog-Api-Key", props.apiKey())
				.retrieve()
				.body(VideoListResponse.class);
		}
		catch (HttpStatusCodeException e) {
			log.warn("YouTube API answered {} for video {}", e.getStatusCode().value(), videoId);
			throw new YouTubeUnavailableException(e.getStatusCode().value() == 403
					? "YouTube refused the request. The daily quota may be used up; try again tomorrow."
					: "YouTube returned an error. Try again in a minute.");
		}
		catch (RestClientException e) {
			log.warn("YouTube API call failed for video {}: {}", videoId, e.getClass().getSimpleName());
			throw new YouTubeUnavailableException("YouTube did not answer in time. Try again in a minute.");
		}
		if (body == null || body.items() == null || body.items().isEmpty()) return Optional.empty();
		return Optional.of(body.items().getFirst().toVideo());
	}
}
