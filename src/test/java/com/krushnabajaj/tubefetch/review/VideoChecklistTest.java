package com.krushnabajaj.tubefetch.review;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.krushnabajaj.tubefetch.review.Check.Verdict;
import com.krushnabajaj.tubefetch.youtube.TestVideos;
import com.krushnabajaj.tubefetch.youtube.Video;

class VideoChecklistTest {

	private final VideoChecklist checklist = new VideoChecklist();

	@Test
	void titleFitsOrGetsCutOff() {
		assertThat(checklist.title("Build a REST API with Spring Boot in 20 minutes").verdict()).isEqualTo(Verdict.GOOD);
		assertThat(checklist.title("x".repeat(71)).verdict()).isEqualTo(Verdict.WARN);
		assertThat(checklist.title("Short").verdict()).isEqualTo(Verdict.WARN);
		assertThat(checklist.title("").verdict()).isEqualTo(Verdict.BAD);
		assertThat(checklist.title("x".repeat(58)).value()).isEqualTo("58 of 100 characters");
	}

	@Test
	void tagsReportCountAndBudget() {
		Check tags = checklist.tags(TestVideos.withTags(List.of("spring boot", "java")));
		assertThat(tags.verdict()).isEqualTo(Verdict.GOOD);
		assertThat(tags.value()).isEqualTo("2 tags, 18 of 500 characters");
		assertThat(checklist.tags(TestVideos.withTags(List.of())).verdict()).isEqualTo(Verdict.WARN);
	}

	@Test
	void descriptionLength() {
		assertThat(checklist.description("").verdict()).isEqualTo(Verdict.BAD);
		assertThat(checklist.description("Too short.").verdict()).isEqualTo(Verdict.WARN);
		assertThat(checklist.description("a".repeat(1200)).value()).isEqualTo("1,200 characters");
		assertThat(checklist.description("a".repeat(300)).verdict()).isEqualTo(Verdict.GOOD);
	}

	@Test
	void hashtagsAreCountedOnceEachAndCappedAt60() {
		assertThat(VideoChecklist.countHashtags("#Java and #java and #spring, not a#tag or &#39;")).isEqualTo(2);
		Video none = TestVideos.with("Title here that is fine", "No tags here", 100L, 5L, true);
		assertThat(checklist.hashtags(none).verdict()).isEqualTo(Verdict.WARN);
		StringBuilder many = new StringBuilder();
		for (int i = 0; i < 61; i++) many.append("#tag").append(i).append(' ');
		Video spam = TestVideos.with("Title here that is fine", many.toString(), 100L, 5L, true);
		assertThat(checklist.hashtags(spam).verdict()).isEqualTo(Verdict.BAD);
	}

	@Test
	void likeRateIsSkippedWhenLikesAreHidden() {
		assertThat(checklist.likeRate(TestVideos.with("t", "d", 1000L, null, true))).isNull();
		assertThat(checklist.likeRate(TestVideos.with("t", "d", 0L, 0L, true))).isNull();
		assertThat(checklist.likeRate(TestVideos.with("t", "d", 1000L, 50L, true)).value()).isEqualTo("5.0% of viewers liked it");
		assertThat(checklist.likeRate(TestVideos.with("t", "d", 1000L, 5L, true)).verdict()).isEqualTo(Verdict.WARN);
	}

	@Test
	void fullReviewHasEveryCheck() {
		assertThat(checklist.review(TestVideos.sample())).extracting(Check::name)
			.containsExactly("Title", "Tags", "Description", "Hashtags", "Captions", "Likes");
	}
}
