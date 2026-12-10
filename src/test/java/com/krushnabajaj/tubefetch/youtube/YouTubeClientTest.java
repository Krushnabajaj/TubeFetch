package com.krushnabajaj.tubefetch.youtube;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.krushnabajaj.tubefetch.config.YouTubeProperties;

class YouTubeClientTest {

	private static final String BASE = "https://youtube.test/v3";

	private MockRestServiceServer server;
	private YouTubeClient client;

	@BeforeEach
	void setUp() {
		RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
		server = MockRestServiceServer.bindTo(builder).build();
		client = new YouTubeClient(builder.build(), new YouTubeProperties("test-key", URI.create(BASE), null));
	}

	@Test
	void readsTitleTagsStatsAndLength() {
		server.expect(requestTo(org.hamcrest.Matchers.startsWith(BASE + "/videos")))
			.andExpect(queryParam("id", "abcDEF12345"))
			.andExpect(queryParam("part", "snippet,statistics,contentDetails"))
			.andExpect(header("X-Goog-Api-Key", "test-key"))
			.andRespond(withSuccess(new ClassPathResource("youtube/video.json"), MediaType.APPLICATION_JSON));

		Video v = client.findVideo("abcDEF12345").orElseThrow();

		assertThat(v.title()).isEqualTo("Build a REST API with Spring Boot in 20 minutes");
		assertThat(v.channelTitle()).isEqualTo("Test Channel");
		assertThat(v.publishedAt()).isEqualTo(Instant.parse("2024-03-12T09:30:00Z"));
		assertThat(v.tags()).containsExactly("spring boot", "java", "rest api");
		assertThat(v.thumbnailUrl()).endsWith("hqdefault.jpg");
		assertThat(v.duration()).isEqualTo(Duration.ofMinutes(20).plusSeconds(5));
		assertThat(v.views()).isEqualTo(125_000L);
		assertThat(v.likes()).isEqualTo(4_200L);
		assertThat(v.comments()).isEqualTo(310L);
		assertThat(v.hd()).isTrue();
		assertThat(v.captions()).isTrue();
		server.verify();
	}

	@Test
	void keyNeverAppearsInTheUrl() {
		server.expect(requestTo(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("test-key"))))
			.andRespond(withSuccess("{\"items\":[]}", MediaType.APPLICATION_JSON));
		client.findVideo("abcDEF12345");
		server.verify();
	}

	@Test
	void noItemsMeansNotFound() {
		server.expect(requestTo(org.hamcrest.Matchers.startsWith(BASE)))
			.andRespond(withSuccess("{\"items\":[]}", MediaType.APPLICATION_JSON));
		assertThat(client.findVideo("abcDEF12345")).isEmpty();
	}

	@Test
	void quotaErrorBecomesUnavailable() {
		server.expect(requestTo(org.hamcrest.Matchers.startsWith(BASE))).andRespond(withStatus(HttpStatus.FORBIDDEN));
		assertThatThrownBy(() -> client.findVideo("abcDEF12345"))
			.isInstanceOf(YouTubeUnavailableException.class)
			.hasMessageContaining("quota");
	}

	@Test
	void serverErrorBecomesUnavailable() {
		server.expect(requestTo(org.hamcrest.Matchers.startsWith(BASE))).andRespond(withStatus(HttpStatus.BAD_GATEWAY));
		assertThatThrownBy(() -> client.findVideo("abcDEF12345")).isInstanceOf(YouTubeUnavailableException.class);
	}

	@Test
	void missingKeyFailsBeforeCallingYouTube() {
		YouTubeClient noKey = new YouTubeClient(RestClient.create(), new YouTubeProperties(" ", URI.create(BASE), null));
		assertThatThrownBy(() -> noKey.findVideo("abcDEF12345"))
			.isInstanceOf(YouTubeUnavailableException.class)
			.hasMessageContaining("no YouTube API key");
	}
}
