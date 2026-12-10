package com.krushnabajaj.tubefetch.tracking;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

class GrowthTest {

	private final Instant t0 = Instant.parse("2026-03-10T00:00:00Z");

	private Snapshot at(int hours, Long views) {
		return new Snapshot(t0.plus(Duration.ofHours(hours)), views, null, null);
	}

	@Test
	void needsTwoPointsWithViews() {
		assertThat(Growth.of(List.of())).isNull();
		assertThat(Growth.of(List.of(at(0, 100L)))).isNull();
		assertThat(Growth.of(List.of(at(0, 100L), at(3, null)))).isNull();
	}

	@Test
	void measuresGainSinceTrackingStartedAndThePaceOverTheLastDay() {
		Growth g = Growth.of(List.of(at(0, 1_000L), at(12, 3_000L), at(30, 6_000L), at(36, 9_000L)));
		assertThat(g.gained()).isEqualTo(8_000L);
		assertThat(g.since()).isEqualTo(t0);
		// Last point is at 36h; the newest point at least 24h older is the one at 12h: 6,000 views in 24 hours.
		assertThat(g.perHour()).isEqualTo(250L);
		assertThat(g.checks()).isEqualTo(4);
	}

	@Test
	void noPaceWhenThePointsAreMinutesApart() {
		Growth g = Growth.of(List.of(new Snapshot(t0, 10L, null, null), new Snapshot(t0.plusSeconds(60), 12L, null, null)));
		assertThat(g.gained()).isEqualTo(2L);
		assertThat(g.perHour()).isNull();
	}
}
