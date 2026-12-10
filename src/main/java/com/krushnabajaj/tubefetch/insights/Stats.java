package com.krushnabajaj.tubefetch.insights;

import java.util.List;
import java.util.Objects;

/** Small helpers for view counts, where a hidden count is null and is left out. */
final class Stats {

	private Stats() {
	}

	static Long average(List<Long> values) {
		List<Long> v = values.stream().filter(Objects::nonNull).toList();
		return v.isEmpty() ? null : Math.round(v.stream().mapToLong(Long::longValue).average().orElse(0));
	}

	static Long median(List<Long> values) {
		List<Long> v = values.stream().filter(Objects::nonNull).sorted().toList();
		if (v.isEmpty()) return null;
		int mid = v.size() / 2;
		return v.size() % 2 == 1 ? v.get(mid) : Math.round((v.get(mid - 1) + v.get(mid)) / 2.0);
	}
}
