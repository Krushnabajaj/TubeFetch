package com.krushnabajaj.tubefetch.web;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;

import org.springframework.stereotype.Component;

import com.krushnabajaj.tubefetch.review.Check;
import com.krushnabajaj.tubefetch.review.VideoChecklist;
import com.krushnabajaj.tubefetch.youtube.DescriptionParser;
import com.krushnabajaj.tubefetch.youtube.Video;

/** Two videos side by side, with the better number marked where "better" means something. */
@Component
public class VideoComparer {

	public enum Side {
		A, B, NONE
	}

	public record Row(String label, String a, String b, Side winner) {
	}

	public record Comparison(Video a, Video b, List<Row> rows, List<String> sharedTags, int winsA, int winsB) {
	}

	private final Format fmt;
	private final VideoChecklist checklist;
	private final Clock clock;

	public VideoComparer(Format fmt, VideoChecklist checklist, Clock clock) {
		this.fmt = fmt;
		this.checklist = checklist;
		this.clock = clock;
	}

	public Comparison compare(Video a, Video b) {
		List<Row> rows = new ArrayList<>();
		rows.add(higher("Views", a.views(), b.views(), fmt::full));
		rows.add(higher("Views a day", perDay(a), perDay(b), fmt::compact));
		rows.add(higher("Likes", a.likes(), b.likes(), fmt::full));
		rows.add(higher("Comments", a.comments(), b.comments(), fmt::full));
		rows.add(higherRate("Likes per 1,000 views", a.likes(), a.views(), b.likes(), b.views()));
		rows.add(higherRate("Comments per 1,000 views", a.comments(), a.views(), b.comments(), b.views()));
		rows.add(higher("Checklist", (long) good(a), (long) good(b), n -> n + " of " + checklist.review(a).size() + " good"));
		rows.add(new Row("Length", fmt.length(a.duration()), fmt.length(b.duration()), Side.NONE));
		rows.add(new Row("Published", fmt.date(a.publishedAt()), fmt.date(b.publishedAt()), Side.NONE));
		rows.add(new Row("Tags", a.tags().size() + " tags", b.tags().size() + " tags", Side.NONE));
		rows.add(new Row("Chapters", String.valueOf(DescriptionParser.chapters(a.description()).size()),
				String.valueOf(DescriptionParser.chapters(b.description()).size()), Side.NONE));
		rows.add(new Row("Category", a.category(), b.category(), Side.NONE));

		Set<String> tagsB = new HashSet<>(b.tags().stream().map(t -> t.toLowerCase(Locale.ROOT)).toList());
		List<String> shared = a.tags().stream().filter(t -> tagsB.contains(t.toLowerCase(Locale.ROOT))).distinct().toList();
		int winsA = (int) rows.stream().filter(r -> r.winner() == Side.A).count();
		int winsB = (int) rows.stream().filter(r -> r.winner() == Side.B).count();
		return new Comparison(a, b, rows, shared, winsA, winsB);
	}

	private Long perDay(Video v) {
		if (v.views() == null || v.publishedAt() == null) return null;
		double days = Math.max(1, Duration.between(v.publishedAt(), clock.instant()).toHours() / 24.0);
		return Math.round(v.views() / days);
	}

	private int good(Video v) {
		return (int) checklist.review(v).stream().filter(c -> c.verdict() == Check.Verdict.GOOD).count();
	}

	private static Row higher(String label, Long a, Long b, Function<Long, String> show) {
		Side w = a == null || b == null || a.equals(b) ? Side.NONE : a > b ? Side.A : Side.B;
		return new Row(label, a == null ? "Hidden" : show.apply(a), b == null ? "Hidden" : show.apply(b), w);
	}

	private Row higherRate(String label, Long na, Long va, Long nb, Long vb) {
		String a = fmt.per1000(na, va);
		String b = fmt.per1000(nb, vb);
		Side w = Side.NONE;
		if (a != null && b != null) {
			double ra = 1000.0 * na / va;
			double rb = 1000.0 * nb / vb;
			w = ra == rb ? Side.NONE : ra > rb ? Side.A : Side.B;
		}
		return new Row(label, a == null ? "Hidden" : a, b == null ? "Hidden" : b, w);
	}
}
