package com.krushnabajaj.tubefetch.youtube;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads chapters and links out of a video description. */
public final class DescriptionParser {

	public record Chapter(int seconds, String time, String title) {
	}

	public record Link(String url, String host, String path) {
	}

	private static final Pattern CHAPTER = Pattern.compile(
			"^\\s*[\\[(]?((?:(\\d{1,2}):)?(\\d{1,2}):(\\d{2}))[\\])]?\\s*[-:|.\\u2013\\u2014]?\\s+(.+?)\\s*$");
	private static final Pattern URL = Pattern.compile("https?://[^\\s<>\"']+");

	private DescriptionParser() {
	}

	/**
	 * Chapters the way YouTube accepts them: the first starts at 0:00, there are
	 * at least 3, and each starts after the one before.
	 */
	public static List<Chapter> chapters(String description) {
		List<Chapter> out = new ArrayList<>();
		if (description == null) return out;
		for (String line : description.split("\\R")) {
			Matcher m = CHAPTER.matcher(line);
			if (!m.matches()) continue;
			int h = m.group(2) == null ? 0 : Integer.parseInt(m.group(2));
			int s = h * 3600 + Integer.parseInt(m.group(3)) * 60 + Integer.parseInt(m.group(4));
			if (!out.isEmpty() && s <= out.getLast().seconds()) continue;
			out.add(new Chapter(s, m.group(1), m.group(5)));
		}
		return out.size() >= 3 && out.getFirst().seconds() == 0 ? out : List.of();
	}

	/** Each web link in the description once, in order, at most 12. */
	public static List<Link> links(String description) {
		Set<String> seen = new LinkedHashSet<>();
		if (description != null) {
			Matcher m = URL.matcher(description);
			while (m.find() && seen.size() < 12) seen.add(m.group().replaceAll("[.,;:!?)\\]]+$", ""));
		}
		List<Link> out = new ArrayList<>();
		for (String url : seen) {
			try {
				URI uri = URI.create(url);
				if (uri.getHost() == null) continue;
				String path = uri.getRawPath() == null || uri.getRawPath().equals("/") ? "" : uri.getRawPath();
				out.add(new Link(url, uri.getHost().replaceFirst("^www\\.", ""), path));
			}
			catch (IllegalArgumentException ignored) {
				// Not a usable link; skip it.
			}
		}
		return out;
	}
}
