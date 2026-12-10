package com.krushnabajaj.tubefetch.youtube;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Made-up videos for tests. */
public final class TestVideos {

	private TestVideos() {
	}

	static final List<Thumbnail> THUMBS = List.of(
			new Thumbnail("default", "https://i.ytimg.com/vi/x/default.jpg", 120, 90),
			new Thumbnail("medium", "https://i.ytimg.com/vi/x/mqdefault.jpg", 320, 180),
			new Thumbnail("high", "https://i.ytimg.com/vi/x/hqdefault.jpg", 480, 360));

	public static Video sample() {
		return new Video("abcDEF12345", "Build a REST API with Spring Boot in 20 minutes",
				"A step-by-step walkthrough of a Spring Boot REST API.\n\n0:00 Intro\n1:20 Setup\n5:45 Controllers\n\nCode: https://github.com/example/demo\n\n#java #springboot",
				"Test Channel", "UCtest", Instant.parse("2024-03-12T09:30:00Z"), List.of("spring boot", "java", "rest api"),
				THUMBS, "28", Duration.ofMinutes(20).plusSeconds(5), 125_000L, 4_200L, 310L, true, true);
	}

	public static Video withTags(List<String> tags) {
		Video s = sample();
		return new Video(s.id(), s.title(), s.description(), s.channelTitle(), s.channelId(), s.publishedAt(), tags,
				s.thumbnails(), s.categoryId(), s.duration(), s.views(), s.likes(), s.comments(), s.hd(), s.captions());
	}

	public static Video with(String title, String description, Long views, Long likes, boolean captions) {
		Video s = sample();
		return new Video(s.id(), title, description, s.channelTitle(), s.channelId(), s.publishedAt(), s.tags(),
				s.thumbnails(), s.categoryId(), s.duration(), views, likes, s.comments(), s.hd(), captions);
	}

	public static Video other(String id, String title) {
		Video s = sample();
		return new Video(id, title, "", s.channelTitle(), s.channelId(), s.publishedAt(), List.of(), s.thumbnails(),
				s.categoryId(), Duration.ofMinutes(3), 9_000L, 300L, 12L, true, false);
	}

	public static Channel channel() {
		return new Channel("UCtest", "Test Channel", "@testchannel", "https://yt3.ggpht.com/a.jpg", 52_000L, 140L,
				3_400_000L, "UUtest");
	}
}
