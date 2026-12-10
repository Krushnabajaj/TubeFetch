package com.krushnabajaj.tubefetch.web;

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
}
