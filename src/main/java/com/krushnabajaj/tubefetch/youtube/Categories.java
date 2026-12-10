package com.krushnabajaj.tubefetch.youtube;

import java.util.Map;

/** YouTube's standard video category ids and their names. */
public final class Categories {

	private static final Map<String, String> NAMES = Map.ofEntries(
			Map.entry("1", "Film & Animation"), Map.entry("2", "Autos & Vehicles"), Map.entry("10", "Music"),
			Map.entry("15", "Pets & Animals"), Map.entry("17", "Sports"), Map.entry("19", "Travel & Events"),
			Map.entry("20", "Gaming"), Map.entry("22", "People & Blogs"), Map.entry("23", "Comedy"),
			Map.entry("24", "Entertainment"), Map.entry("25", "News & Politics"), Map.entry("26", "Howto & Style"),
			Map.entry("27", "Education"), Map.entry("28", "Science & Technology"), Map.entry("29", "Nonprofits & Activism"));

	private Categories() {
	}

	public static String name(String id) {
		return id == null ? null : NAMES.get(id);
	}
}
