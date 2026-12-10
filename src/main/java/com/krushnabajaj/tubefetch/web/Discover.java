package com.krushnabajaj.tubefetch.web;

import java.util.List;

/** The countries and categories the home page's trending list can show. */
final class Discover {

	record Option(String code, String label) {
	}

	static final List<Option> REGIONS = List.of(
			new Option("IN", "India"), new Option("US", "United States"), new Option("GB", "United Kingdom"),
			new Option("CA", "Canada"), new Option("AU", "Australia"), new Option("JP", "Japan"));

	/** Category ids from YouTube; "all" means no filter. */
	static final List<Option> CATEGORIES = List.of(
			new Option("all", "All"), new Option("10", "Music"), new Option("20", "Gaming"), new Option("17", "Sports"),
			new Option("24", "Entertainment"), new Option("25", "News"), new Option("28", "Science & Tech"));

	/** Famous public videos for the "Try one" links, so a visitor never needs to hunt for a link. */
	record Example(String label, String link) {
	}

	static final List<Example> EXAMPLES = List.of(
			new Example("Me at the zoo", "https://www.youtube.com/watch?v=jNQXAC9IVRw"),
			new Example("Gangnam Style", "https://youtu.be/9bZkp7q19f0"),
			new Example("Despacito", "https://www.youtube.com/watch?v=kJQP7kiw5Fk"));

	private Discover() {
	}

	static String region(String code) {
		return REGIONS.stream().map(Option::code).filter(c -> c.equalsIgnoreCase(code)).findFirst().orElse("IN");
	}

	static String category(String code) {
		return CATEGORIES.stream().map(Option::code).filter(c -> c.equals(code)).findFirst().orElse("all");
	}

	static String label(List<Option> options, String code) {
		return options.stream().filter(o -> o.code().equals(code)).map(Option::label).findFirst().orElse(code);
	}
}
