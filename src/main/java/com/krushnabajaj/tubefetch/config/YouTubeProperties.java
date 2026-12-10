package com.krushnabajaj.tubefetch.config;

import java.net.URI;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings for the YouTube Data API. The key comes from the YOUTUBE_API_KEY
 * environment variable (or a local .env file) and is never committed.
 */
@ConfigurationProperties("youtube")
public record YouTubeProperties(String apiKey, URI baseUrl, Duration timeout) {

	public YouTubeProperties {
		if (baseUrl == null) baseUrl = URI.create("https://www.googleapis.com/youtube/v3");
		if (timeout == null) timeout = Duration.ofSeconds(5);
	}

	public boolean hasApiKey() {
		return apiKey != null && !apiKey.isBlank();
	}
}
