package com.krushnabajaj.tubefetch.youtube;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class VideoTest {

	@Test
	void countsTagCharactersTheWayYouTubeDoes() {
		// "spring boot" has a space, so YouTube wraps it in quotes: 11 + 2, then "java" 4, plus 1 comma.
		assertThat(TestVideos.withTags(List.of("spring boot", "java")).tagCharacters()).isEqualTo(18);
		assertThat(TestVideos.withTags(List.of()).tagCharacters()).isZero();
	}

	@Test
	void buildsLinks() {
		Video v = TestVideos.withTags(List.of());
		assertThat(v.url()).isEqualTo("https://www.youtube.com/watch?v=abcDEF12345");
		assertThat(v.channelUrl()).isEqualTo("https://www.youtube.com/channel/UCtest");
	}
}
