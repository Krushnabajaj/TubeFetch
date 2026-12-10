package com.krushnabajaj.tubefetch.insights;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.krushnabajaj.tubefetch.youtube.Channel;
import com.krushnabajaj.tubefetch.youtube.Video;

/**
 * How a channel's latest uploads are doing. Each upload is measured against the
 * channel's median, so one viral video does not skew "normal". Uploads younger
 * than two days are marked new instead, because they are still collecting views.
 */
public record ChannelReport(Channel channel, List<Entry> uploads, Long averageViews, Long medianViews,
		Double uploadsPerWeek, List<DayStat> days, DayOfWeek bestDay, List<Video> top) {

	static final Duration NEW = Duration.ofDays(2);

	public record Entry(Video video, Double ratio, boolean fresh) {

		/** "2.4x", or "New" for an upload still collecting views. */
		public String label() {
			if (fresh) return "New";
			if (ratio == null) return "";
			return (ratio >= 10 ? String.format(Locale.ENGLISH, "%.0f", ratio) : String.format(Locale.ENGLISH, "%.1f", ratio)) + "x";
		}

		/** "above", "below" or "normal", for colouring. */
		public String trend() {
			if (fresh || ratio == null) return "normal";
			return ratio >= 1.5 ? "above" : ratio <= 0.67 ? "below" : "normal";
		}
	}

	public record DayStat(DayOfWeek day, int uploads, Long medianViews) {

		public String name() {
			return day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
		}
	}

	public static ChannelReport of(Channel channel, List<Video> videos, Instant now) {
		List<Video> newestFirst = videos.stream()
			.filter(v -> v.publishedAt() != null)
			.sorted(Comparator.comparing(Video::publishedAt).reversed())
			.toList();
		List<Video> settled = newestFirst.stream().filter(v -> !isFresh(v, now)).toList();
		List<Long> views = settled.stream().map(Video::views).toList();
		Long median = Stats.median(views);

		List<Entry> entries = newestFirst.stream().map(v -> {
			boolean fresh = isFresh(v, now);
			Double ratio = fresh || v.views() == null || median == null || median == 0 ? null : (double) v.views() / median;
			return new Entry(v, ratio, fresh);
		}).toList();

		Double perWeek = null;
		if (newestFirst.size() >= 2) {
			double days = Duration.between(newestFirst.getLast().publishedAt(), newestFirst.getFirst().publishedAt()).toHours() / 24.0;
			if (days >= 1) perWeek = (newestFirst.size() - 1) / (days / 7.0);
		}

		Map<DayOfWeek, List<Video>> byDay = new EnumMap<>(DayOfWeek.class);
		for (Video v : settled) byDay.computeIfAbsent(v.publishedAt().atZone(ZoneOffset.UTC).getDayOfWeek(), d -> new java.util.ArrayList<>()).add(v);
		List<DayStat> days = byDay.entrySet().stream()
			.map(e -> new DayStat(e.getKey(), e.getValue().size(), Stats.median(e.getValue().stream().map(Video::views).toList())))
			.toList();
		DayOfWeek best = days.stream()
			.filter(d -> d.uploads() >= 2 && d.medianViews() != null)
			.max(Comparator.comparingLong(DayStat::medianViews))
			.map(DayStat::day).orElse(null);

		List<Video> top = newestFirst.stream()
			.filter(v -> v.views() != null)
			.sorted(Comparator.comparingLong(Video::views).reversed())
			.limit(3).toList();

		return new ChannelReport(channel, entries, Stats.average(views), median, perWeek, days, best, top);
	}

	/** Uploads oldest first, for the chart. */
	public List<Entry> chronological() {
		return uploads.reversed();
	}

	public long maxViews() {
		return uploads.stream().map(e -> e.video().views()).filter(Objects::nonNull).mapToLong(Long::longValue).max().orElse(0);
	}

	private static boolean isFresh(Video v, Instant now) {
		return v.publishedAt().isAfter(now.minus(NEW));
	}
}
