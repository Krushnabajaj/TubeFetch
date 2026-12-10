package com.krushnabajaj.tubefetch.insights;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.krushnabajaj.tubefetch.youtube.TestVideos;
import com.krushnabajaj.tubefetch.youtube.Video;

class ChannelReportTest {

	// A Thursday.
	private final Instant now = Instant.parse("2026-03-12T12:00:00Z");

	private Video upload(String id, long views, int daysAgo) {
		Video v = TestVideos.other(id, "Video " + id);
		return new Video(v.id(), v.title(), "", v.channelTitle(), v.channelId(), now.minus(Duration.ofDays(daysAgo)), List.of(),
				v.thumbnails(), v.categoryId(), v.duration(), views, 10L, 1L, true, false);
	}

	@Test
	void measuresEachUploadAgainstTheMedianAndLeavesNewOnesOut() {
		ChannelReport r = ChannelReport.of(TestVideos.channel(), List.of(
				upload("aaaaaaaaaaa", 1_000, 21),
				upload("bbbbbbbbbbb", 2_000, 14),
				upload("ccccccccccc", 9_000, 7),
				upload("ddddddddddd", 50, 1)), now);

		assertThat(r.medianViews()).isEqualTo(2_000L);
		assertThat(r.averageViews()).isEqualTo(4_000L);
		assertThat(r.uploads()).extracting(e -> e.video().id())
			.containsExactly("ddddddddddd", "ccccccccccc", "bbbbbbbbbbb", "aaaaaaaaaaa");
		assertThat(r.uploads().get(0).label()).isEqualTo("New");
		assertThat(r.uploads().get(1).label()).isEqualTo("4.5x");
		assertThat(r.uploads().get(1).trend()).isEqualTo("above");
		assertThat(r.uploads().get(3).trend()).isEqualTo("below");
		assertThat(r.top()).extracting(Video::id).first().isEqualTo("ccccccccccc");
	}

	@Test
	void worksOutUploadsAWeekAndTheBestDay() {
		ChannelReport r = ChannelReport.of(TestVideos.channel(), List.of(
				upload("aaaaaaaaaaa", 1_000, 28), // Thursday
				upload("bbbbbbbbbbb", 3_000, 21), // Thursday
				upload("ccccccccccc", 500, 15),   // Wednesday
				upload("ddddddddddd", 400, 8),    // Wednesday
				upload("eeeeeeeeeee", 2_500, 7)), // Thursday
				now);
		assertThat(r.uploadsPerWeek()).isEqualTo(4 / 3.0);
		assertThat(r.bestDay()).isEqualTo(DayOfWeek.THURSDAY);
	}

	@Test
	void anEmptyChannelHasNoNumbers() {
		ChannelReport r = ChannelReport.of(TestVideos.channel(), List.of(), now);
		assertThat(r.medianViews()).isNull();
		assertThat(r.uploadsPerWeek()).isNull();
		assertThat(r.bestDay()).isNull();
	}
}
