package com.krushnabajaj.tubefetch.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** How many lookups one visitor (by IP address) may make per window. */
@ConfigurationProperties("tubefetch.rate-limit")
public record RateLimitProperties(int requests, Duration window) {

	public RateLimitProperties {
		if (requests <= 0) requests = 30;
		if (window == null) window = Duration.ofMinutes(1);
	}
}
