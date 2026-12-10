package com.krushnabajaj.tubefetch.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.krushnabajaj.tubefetch.review.VideoChecklist;
import com.krushnabajaj.tubefetch.web.VideoComparer.Row;
import com.krushnabajaj.tubefetch.web.VideoComparer.Side;
import com.krushnabajaj.tubefetch.youtube.TestVideos;
import com.krushnabajaj.tubefetch.youtube.Video;

class VideoComparerTest {

	private final Clock clock = Clock.fixed(Instant.parse("2026-03-12T12:00:00Z"), ZoneOffset.UTC);
	private final VideoComparer comparer = new VideoComparer(new Format(clock), new VideoChecklist(), clock);

	private static Row row(VideoComparer.Comparison c, String label) {
		return c.rows().stream().filter(r -> r.label().equals(label)).findFirst().orElseThrow();
	}

	@Test
	void marksTheStrongerNumberAndCountsWins() {
		Video a = TestVideos.sample(); // 125,000 views, 4,200 likes, tags: spring boot, java, rest api
		Video s = TestVideos.sample();
		Video b = new Video("bbbbbbbbbbb", s.title(), s.description(), s.channelTitle(), s.channelId(), s.publishedAt(),
				List.of("Java", "kotlin"), s.thumbnails(), s.categoryId(), s.duration(), 500_000L, 4_000L, null, s.hd(), s.captions());

		VideoComparer.Comparison c = comparer.compare(a, b);

		assertThat(row(c, "Views").winner()).isEqualTo(Side.B);
		assertThat(row(c, "Views").b()).isEqualTo("500,000");
		assertThat(row(c, "Likes").winner()).isEqualTo(Side.A);
		assertThat(row(c, "Likes per 1,000 views").winner()).isEqualTo(Side.A);
		assertThat(row(c, "Comments").winner()).isEqualTo(Side.NONE);
		assertThat(row(c, "Comments").b()).isEqualTo("Hidden");
		assertThat(row(c, "Length").winner()).isEqualTo(Side.NONE);
		assertThat(c.sharedTags()).containsExactly("java");
		assertThat(c.winsA() + c.winsB()).isEqualTo((int) c.rows().stream().filter(r -> r.winner() != Side.NONE).count());
	}
}
