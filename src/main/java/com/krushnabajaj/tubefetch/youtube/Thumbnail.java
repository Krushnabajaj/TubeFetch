package com.krushnabajaj.tubefetch.youtube;

/** One size of a video's thumbnail image, e.g. "maxres" at 1280x720. */
public record Thumbnail(String size, String url, int width, int height) {

	public String label() {
		return switch (size) {
			case "maxres" -> "Max";
			case "standard" -> "Standard";
			case "high" -> "High";
			case "medium" -> "Medium";
			default -> "Small";
		};
	}
}
