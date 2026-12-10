package com.krushnabajaj.tubefetch.tracking;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * How a video's views changed while TubeFetch tracked it.
 *
 * @param gained  views added between the first and the latest snapshot
 * @param since   when tracking started
 * @param perHour recent pace, measured over about the last day, or null when the
 *                snapshots are too close together to say
 */
public record Growth(List<Snapshot> points, long gained, Instant since, Long perHour) {

	/** Null until there are two snapshots with a view count. */
	public static Growth of(List<Snapshot> history) {
		List<Snapshot> points = history.stream().filter(s -> s.views() != null).toList();
		if (points.size() < 2) return null;
		Snapshot first = points.getFirst();
		Snapshot last = points.getLast();

		// Pace over the last day: compare with the newest snapshot that is at least a day older than the latest.
		Instant dayBefore = last.takenAt().minus(Duration.ofHours(24));
		Snapshot base = first;
		for (Snapshot s : points) {
			if (!s.takenAt().isAfter(dayBefore)) base = s;
		}
		double hours = Duration.between(base.takenAt(), last.takenAt()).toMinutes() / 60.0;
		Long perHour = hours >= 0.5 ? Math.round((last.views() - base.views()) / hours) : null;
		return new Growth(points, last.views() - first.views(), first.takenAt(), perHour);
	}

	public int checks() {
		return points.size();
	}
}
