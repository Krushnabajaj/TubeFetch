package com.krushnabajaj.tubefetch.web;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.krushnabajaj.tubefetch.insights.ChannelReport;
import com.krushnabajaj.tubefetch.tracking.Snapshot;

/** Small SVG charts drawn on the server, so the pages need no chart library. Used as ${@chart...}. */
@Component("chart")
public class Chart {

	public record Point(double x, double y, String label) {
	}

	public record Line(String path, String area, List<Point> points, int width, int height) {
	}

	public record Bar(double x, double y, double width, double height, ChannelReport.Entry entry) {
	}

	public record Bars(List<Bar> bars, Double medianY, int width, int height) {
	}

	/** Views over time. Needs at least two snapshots with a view count. */
	public Line growth(List<Snapshot> snapshots, int width, int height) {
		List<Snapshot> pts = snapshots.stream().filter(s -> s.views() != null).toList();
		if (pts.size() < 2) return null;
		Instant t0 = pts.getFirst().takenAt();
		double span = Math.max(1, pts.getLast().takenAt().toEpochMilli() - t0.toEpochMilli());
		long min = pts.stream().mapToLong(Snapshot::views).min().orElse(0);
		long max = pts.stream().mapToLong(Snapshot::views).max().orElse(1);
		double range = Math.max(1, max - min);
		double pad = 6;

		List<Point> points = new ArrayList<>();
		StringBuilder path = new StringBuilder();
		for (Snapshot s : pts) {
			double x = pad + (s.takenAt().toEpochMilli() - t0.toEpochMilli()) / span * (width - 2 * pad);
			double y = pad + (1 - (s.views() - min) / range) * (height - 2 * pad);
			path.append(path.isEmpty() ? "M" : " L").append(n(x)).append(' ').append(n(y));
			points.add(new Point(x, y, String.format(Locale.ENGLISH, "%,d views", s.views())));
		}
		String area = path + " L" + n(points.getLast().x()) + " " + height + " L" + n(points.getFirst().x()) + " " + height + " Z";
		return new Line(path.toString(), area, points, width, height);
	}

	/** One bar per upload, oldest on the left, with the channel's median as a line. */
	public Bars uploads(ChannelReport report, int width, int height) {
		List<ChannelReport.Entry> entries = report.chronological();
		if (entries.isEmpty()) return null;
		double max = Math.max(1, report.maxViews());
		double slot = (double) width / entries.size();
		double gap = Math.min(6, slot * 0.25);
		List<Bar> bars = new ArrayList<>();
		for (int i = 0; i < entries.size(); i++) {
			Long v = entries.get(i).video().views();
			double h = v == null ? 0 : Math.max(2, v / max * (height - 4));
			bars.add(new Bar(i * slot + gap / 2, height - h, slot - gap, h, entries.get(i)));
		}
		Double medianY = report.medianViews() == null ? null : height - report.medianViews() / max * (height - 4);
		return new Bars(bars, medianY, width, height);
	}

	private static String n(double v) {
		return String.format(Locale.ENGLISH, "%.1f", v);
	}
}
