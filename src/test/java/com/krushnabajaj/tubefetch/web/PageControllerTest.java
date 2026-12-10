package com.krushnabajaj.tubefetch.web;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.krushnabajaj.tubefetch.review.VideoChecklist;
import com.krushnabajaj.tubefetch.youtube.TestVideos;
import com.krushnabajaj.tubefetch.youtube.VideoNotFoundException;
import com.krushnabajaj.tubefetch.youtube.VideoService;
import com.krushnabajaj.tubefetch.youtube.YouTubeUnavailableException;

@WebMvcTest({ PageController.class, ApiController.class })
@Import({ VideoChecklist.class, Format.class })
class PageControllerTest {

	@Autowired
	MockMvc mvc;

	@MockitoBean
	VideoService videos;

	@MockitoBean
	RateLimiter limiter;

	@Test
	void homePageOffersExamples() throws Exception {
		mvc.perform(get("/"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Read the details YouTube")))
			.andExpect(content().string(containsString("Me at the zoo")));
	}

	@Test
	void reportShowsTagsStatsAndChecklist() throws Exception {
		given(videos.byId("abcDEF12345")).willReturn(TestVideos.sample());
		mvc.perform(get("/video").param("link", "https://youtu.be/abcDEF12345"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Build a REST API with Spring Boot in 20 minutes")))
			.andExpect(content().string(containsString("3 tags, 29 of 500 characters")))
			.andExpect(content().string(containsString("125K")))
			.andExpect(content().string(containsString("20:05")))
			.andExpect(content().string(containsString("Checklist")));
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
