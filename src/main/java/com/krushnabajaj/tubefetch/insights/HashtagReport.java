package com.krushnabajaj.tubefetch.insights;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.krushnabajaj.tubefetch.youtube.Hashtags;
import com.krushnabajaj.tubefetch.youtube.Video;

/**
 * What the top search results for a hashtag look like: their views, how many are
 * recent, which channels show up, and which hashtags travel with it. It is a
 * sample of YouTube's top results, not every video with the hashtag.
 */
public record HashtagReport(String tag, List<Video> videos, Long averageViews, Long medianViews, int recentCount,
		List<Count> channels, List<Count> related) {

	public record Count(String name, int count) {
	}

	static final Duration RECENT = Duration.ofDays(30);

	public static HashtagReport of(String tag, List<Video> videos, Instant now) {
		List<Long> views = videos.stream().map(Video::views).toList();
		int recent = (int) videos.stream()
			.filter(v -> v.publishedAt() != null && v.publishedAt().isAfter(now.minus(RECENT)))
			.count();

		Map<String, Integer> channels = new LinkedHashMap<>();
		Map<String, Integer> related = new LinkedHashMap<>();
		for (Video v : videos) {
			if (v.channelTitle() != null) channels.merge(v.channelTitle(), 1, Integer::sum);
			for (String t : Hashtags.in(v.title() + "\n" + v.description())) {
				if (!t.equals(tag)) related.merge(t, 1, Integer::sum);
			}
		}
		return new HashtagReport(tag, videos, Stats.average(views), Stats.median(views), recent,
				top(channels, 5, 2), top(related, 12, 2));
	}

	public List<Video> byViews() {
		return videos.stream()
			.sorted(Comparator.comparing(Video::views, Comparator.nullsLast(Comparator.reverseOrder())))
			.toList();
	}

	private static List<Count> top(Map<String, Integer> counts, int limit, int atLeast) {
		return counts.entrySet().stream()
			.filter(e -> e.getValue() >= atLeast)
			.sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
			.limit(limit)
			.map(e -> new Count(e.getKey(), e.getValue()))
			.toList();
	}
}
