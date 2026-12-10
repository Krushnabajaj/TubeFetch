package com.krushnabajaj.tubefetch.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class FormatTest {

	private final Instant now = Instant.parse("2026-03-12T12:00:00Z");
	private final Format fmt = new Format(Clock.fixed(now, ZoneOffset.UTC));

	@Test
	void compactsCounts() {
		assertThat(fmt.compact(999L)).isEqualTo("999");
		assertThat(fmt.compact(1_234L)).isEqualTo("1.2K");
		assertThat(fmt.compact(125_000L)).isEqualTo("125K");
		assertThat(fmt.compact(3_456_789L)).isEqualTo("3.5M");
		assertThat(fmt.compact(2_000_000_000L)).isEqualTo("2B");
		assertThat(fmt.compact(null)).isEqualTo("Hidden");
	}

	@Test
	void formatsLengths() {
		assertThat(fmt.length(Duration.ofSeconds(253))).isEqualTo("4:13");
		assertThat(fmt.length(Duration.ofSeconds(3723))).isEqualTo("1:02:03");
	}

	@Test
	void saysHowLongAgo() {
		assertThat(fmt.ago(now.minusSeconds(30))).isEqualTo("just now");
		assertThat(fmt.ago(now.minus(Duration.ofHours(1)))).isEqualTo("1 hour ago");
		assertThat(fmt.ago(now.minus(Duration.ofDays(3)))).isEqualTo("3 days ago");
		assertThat(fmt.ago(now.minus(Duration.ofDays(800)))).isEqualTo("2 years ago");
	}

	@Test
	void averagesPerDayAndPerThousandViews() {
		assertThat(fmt.perDay(10_000L, now.minus(Duration.ofDays(10)))).isEqualTo("1K");
		assertThat(fmt.perDay(500L, now.minusSeconds(60))).isEqualTo("500");
		assertThat(fmt.per1000(4_200L, 125_000L)).isEqualTo("34");
		assertThat(fmt.per1000(310L, 125_000L)).isEqualTo("2.5");
		assertThat(fmt.per1000(null, 125_000L)).isNull();
	}
}
