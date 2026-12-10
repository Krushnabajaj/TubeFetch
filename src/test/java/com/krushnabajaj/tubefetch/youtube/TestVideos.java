package com.krushnabajaj.tubefetch.youtube;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Made-up videos for tests. */
public final class TestVideos {

	private TestVideos() {
	}

	public static Video sample() {
		return new Video("abcDEF12345", "Build a REST API with Spring Boot in 20 minutes",
				"A step-by-step walkthrough of a Spring Boot REST API.\n\n#java #springboot", "Test Channel", "UCtest",
				Instant.parse("2024-03-12T09:30:00Z"), List.of("spring boot", "java", "rest api"), "https://i.ytimg.com/vi/x/hq.jpg",
				Duration.ofMinutes(20).plusSeconds(5), 125_000L, 4_200L, 310L, true, true);
	}

	public static Video withTags(List<String> tags) {
		Video s = sample();
		return new Video(s.id(), s.title(), s.description(), s.channelTitle(), s.channelId(), s.publishedAt(), tags,
				s.thumbnailUrl(), s.duration(), s.views(), s.likes(), s.comments(), s.hd(), s.captions());
	}

	public static Video with(String title, String description, Long views, Long likes, boolean captions) {
		Video s = sample();
		return new Video(s.id(), title, description, s.channelTitle(), s.channelId(), s.publishedAt(), s.tags(),
				s.thumbnailUrl(), s.duration(), views, likes, s.comments(), s.hd(), captions);
	}
}
