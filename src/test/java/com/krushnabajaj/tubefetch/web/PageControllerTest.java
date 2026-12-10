package com.krushnabajaj.tubefetch.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.krushnabajaj.tubefetch.review.VideoChecklist;
import com.krushnabajaj.tubefetch.youtube.TestVideos;
import com.krushnabajaj.tubefetch.youtube.VideoNotFoundException;
import com.krushnabajaj.tubefetch.youtube.VideoService;
import com.krushnabajaj.tubefetch.youtube.YouTubeUnavailableException;

@WebMvcTest({ PageController.class, ApiController.class })
@Import({ VideoChecklist.class, Format.class, PageControllerTest.FixedClock.class })
class PageControllerTest {

	@TestConfiguration
	static class FixedClock {
		@Bean
		Clock clock() {
			return Clock.fixed(Instant.parse("2026-03-12T09:30:00Z"), ZoneOffset.UTC);
		}
	}

	@Autowired
	MockMvc mvc;

	@MockitoBean
	VideoService videos;

	@MockitoBean
	RateLimiter limiter;

	@Test
	void homePageShowsTrendingVideosAndExamples() throws Exception {
		given(videos.trending("IN", null)).willReturn(List.of(TestVideos.sample(), TestVideos.other("bbbbbbbbbbb", "Second video")));
		mvc.perform(get("/"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("See inside")))
			.andExpect(content().string(containsString("Trending in India")))
			.andExpect(content().string(containsString("Second video")))
			.andExpect(content().string(containsString("/video?link=bbbbbbbbbbb")))
			.andExpect(content().string(containsString("Me at the zoo")))
			.andExpect(content().string(containsString("Designed and built by")));
	}

	@Test
	void homePageFiltersByCountryAndCategory() throws Exception {
		given(videos.trending("US", "10")).willReturn(List.of(TestVideos.sample()));
		mvc.perform(get("/").param("region", "us").param("category", "10"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Trending in United States")));
	}

	@Test
	void unknownCountryFallsBackToIndia() throws Exception {
		mvc.perform(get("/").param("region", "zz").param("category", "999"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Trending in India")));
	}

	@Test
	void homePageStillWorksWhenYouTubeIsDown() throws Exception {
		given(videos.trending(anyString(), any())).willThrow(new YouTubeUnavailableException("down"));
		mvc.perform(get("/"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("could not load right now")));
	}

	@Test
	void reportShowsTagsStatsChaptersChannelAndMore() throws Exception {
		given(videos.byId("abcDEF12345")).willReturn(TestVideos.sample());
		given(videos.channel("UCtest")).willReturn(TestVideos.channel());
		given(videos.moreFromChannel(any(), anyString())).willReturn(List.of(TestVideos.other("ccccccccccc", "Another upload")));
		mvc.perform(get("/video").param("link", "https://youtu.be/abcDEF12345"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Build a REST API with Spring Boot in 20 minutes")))
			.andExpect(content().string(containsString("3 tags, 29 of 500 characters")))
			.andExpect(content().string(containsString("125K")))
			.andExpect(content().string(containsString("20:05")))
			.andExpect(content().string(containsString("Chapters")))
			.andExpect(content().string(containsString("&amp;t=80s")))
			.andExpect(content().string(containsString("github.com")))
			.andExpect(content().string(containsString("52K subscribers")))
			.andExpect(content().string(containsString("Another upload")))
			.andExpect(content().string(containsString("Science &amp; Technology")))
			.andExpect(content().string(containsString("2 years ago")))
			.andExpect(content().string(containsString("Checklist")));
	}

	@Test
	void reportStillShowsWhenTheChannelLookupFails() throws Exception {
		given(videos.byId("abcDEF12345")).willReturn(TestVideos.sample());
		given(videos.channel(anyString())).willThrow(new YouTubeUnavailableException("down"));
		mvc.perform(get("/video").param("link", "abcDEF12345"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Checklist")))
			.andExpect(content().string(not(containsString("More from"))));
	}

	@Test
	void notALinkIsA400Page() throws Exception {
		mvc.perform(get("/video").param("link", "hello"))
			.andExpect(status().isBadRequest())
			.andExpect(content().string(containsString("not a video link")));
	}

	@Test
	void unknownVideoIsA404Page() throws Exception {
		given(videos.byId(anyString())).willThrow(new VideoNotFoundException("abcDEF12345"));
		mvc.perform(get("/video").param("link", "abcDEF12345"))
			.andExpect(status().isNotFound())
			.andExpect(content().string(containsString("Video not found")));
	}

	@Test
	void youTubeDownIsA503Page() throws Exception {
		given(videos.byId(anyString())).willThrow(new YouTubeUnavailableException("YouTube did not answer in time."));
		mvc.perform(get("/video").param("link", "abcDEF12345"))
			.andExpect(status().isServiceUnavailable());
	}

	@Test
	void tooManyLookupsIsA429WithRetryAfter() throws Exception {
		doThrow(new TooManyRequestsException(42)).when(limiter).acquire(anyString());
		mvc.perform(get("/video").param("link", "abcDEF12345"))
			.andExpect(status().isTooManyRequests())
			.andExpect(header().string("Retry-After", "42"));
	}

	@Test
	void apiReturnsJsonReport() throws Exception {
		given(videos.byId("abcDEF12345")).willReturn(TestVideos.sample());
		mvc.perform(get("/api/videos/abcDEF12345"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.video.title").value("Build a REST API with Spring Boot in 20 minutes"))
			.andExpect(jsonPath("$.tagCharacters").value(29))
			.andExpect(jsonPath("$.checks[0].name").value("Title"));
	}

	@Test
	void apiErrorsAreProblemDetails() throws Exception {
		mvc.perform(get("/api/videos/nope"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith("application/problem+json"))
			.andExpect(jsonPath("$.title").value("Invalid video id"));
	}
}
