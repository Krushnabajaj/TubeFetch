package com.krushnabajaj.tubefetch.web;

import java.util.List;

/** Well-known public videos, so a visitor can try TubeFetch without finding a link. */
final class Examples {

	record Example(String label, String link) {
	}

	static final List<Example> ALL = List.of(
			new Example("Me at the zoo", "https://www.youtube.com/watch?v=jNQXAC9IVRw"),
			new Example("Gangnam Style", "https://youtu.be/9bZkp7q19f0"),
			new Example("Despacito", "https://www.youtube.com/watch?v=kJQP7kiw5Fk"));

	private Examples() {
	}
}
