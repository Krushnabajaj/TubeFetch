package com.krushnabajaj.tubefetch.insights;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.krushnabajaj.tubefetch.youtube.TestVideos;
import com.krushnabajaj.tubefetch.youtube.Video;

class HashtagReportTest {

	private final Instant now = Instant.parse("2026-03-12T12:00:00Z");

	private Video video(String id, String channel, long views, int daysAgo, String description) {
		Video v = TestVideos.other(id, "Video " + id);
		return new Video(id, v.title(), description, channel, v.channelId(), now.minus(Duration.ofDays(daysAgo)), List.of(),
				v.thumbnails(), v.categoryId(), v.duration(), views, 1L, 1L, true, false);
	}

	@Test
	void summarisesTheTopResults() {
		HashtagReport r = HashtagReport.of("cricket", List.of(
				video("aaaaaaaaaaa", "Sports Hub", 9_000, 3, "#cricket #ipl #shorts"),
				video("bbbbbbbbbbb", "Sports Hub", 1_000, 100, "#Cricket #ipl"),
				video("ccccccccccc", "Fan Zone", 4_000, 10, "#cricket #shorts"),
				video("ddddddddddd", "Other", 2_000, 400, "#cricket #worldcup")), now);

		assertThat(r.medianViews()).isEqualTo(3_000L);
		assertThat(r.recentCount()).isEqualTo(2);
		assertThat(r.channels()).containsExactly(new HashtagReport.Count("Sports Hub", 2));
		assertThat(r.related()).extracting(HashtagReport.Count::name).containsExactlyInAnyOrder("ipl", "shorts");
		assertThat(r.byViews()).extracting(Video::id).first().isEqualTo("aaaaaaaaaaa");
	}
}
