package com.krushnabajaj.tubefetch.web;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Component;

/** Number, length and date formatting for the templates, used as ${@fmt.compact(...)}. */
@Component("fmt")
public class Format {

	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH).withZone(ZoneOffset.UTC);

	private final Clock clock;

	public Format(Clock clock) {
		this.clock = clock;
	}

	/** 1,234 -> 1.2K, 3,456,789 -> 3.5M. */
	public String compact(Long n) {
		if (n == null) return "Hidden";
		if (n < 1_000) return String.valueOf(n);
		String[] units = { "K", "M", "B" };
		double v = n;
		int i = -1;
		while (v >= 1_000 && i < units.length - 1) {
			v /= 1_000;
			i++;
		}
		String s = v >= 100 ? String.format(Locale.ENGLISH, "%.0f", v) : String.format(Locale.ENGLISH, "%.1f", v).replace(".0", "");
		return s + units[i];
	}

	public String full(Long n) {
		return n == null ? "Hidden by the owner" : String.format(Locale.ENGLISH, "%,d", n);
	}

	/** 4:13, or 1:02:03 for an hour or more. */
	public String length(Duration d) {
		if (d == null) return null;
		long h = d.toHours();
		int m = d.toMinutesPart();
		int s = d.toSecondsPart();
		return h > 0 ? String.format(Locale.ENGLISH, "%d:%02d:%02d", h, m, s) : String.format(Locale.ENGLISH, "%d:%02d", m, s);
	}

	public String date(Instant t) {
		return t == null ? "" : DATE.format(t);
	}

	/** "3 hours ago", "2 years ago". */
	public String ago(Instant t) {
		if (t == null) return "";
		long s = Math.max(0, Duration.between(t, clock.instant()).toSeconds());
		long[] sizes = { 365L * 86400, 30L * 86400, 7L * 86400, 86400, 3600, 60 };
		String[] names = { "year", "month", "week", "day", "hour", "minute" };
		for (int i = 0; i < sizes.length; i++) {
			long n = s / sizes[i];
			if (n >= 1) return n + " " + names[i] + (n == 1 ? "" : "s") + " ago";
		}
		return "just now";
	}

	/** Average views a day since the video went up. */
	public String perDay(Long views, Instant publishedAt) {
		if (views == null || publishedAt == null) return null;
		double days = Math.max(1, Duration.between(publishedAt, clock.instant()).toHours() / 24.0);
		return compact(Math.round(views / days));
	}

	/** How many per 1,000 views, e.g. likes per 1,000 views. */
	public String per1000(Long n, Long views) {
		if (n == null || views == null || views == 0) return null;
		double v = 1000.0 * n / views;
		return v >= 10 ? String.format(Locale.ENGLISH, "%.0f", v) : String.format(Locale.ENGLISH, "%.1f", v);
	}
}
