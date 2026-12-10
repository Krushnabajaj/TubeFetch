package com.krushnabajaj.tubefetch.youtube;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Finds the 11-character video id in anything a person might paste: watch
 * links, youtu.be short links, Shorts, embeds, live links, mobile and music
 * links, or the bare id.
 */
public final class VideoIdParser {

	private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{11}");
	private static final Set<String> YOUTUBE_HOSTS = Set.of("youtube.com", "youtube-nocookie.com");
	private static final Set<String> PATH_PREFIXES = Set.of("shorts", "embed", "live", "v", "e");

	private VideoIdParser() {
	}

	public static Optional<String> parse(String input) {
		if (input == null || input.isBlank()) return Optional.empty();
		String text = input.trim();
		if (ID.matcher(text).matches()) return Optional.of(text);

		if (!text.matches("(?i)^[a-z][a-z0-9+.-]*://.*")) text = "https://" + text;
		URI uri;
		try {
			uri = new URI(text);
		}
		catch (URISyntaxException e) {
			return Optional.empty();
		}
		if (uri.getHost() == null) return Optional.empty();

		String host = uri.getHost().toLowerCase(Locale.ROOT).replaceFirst("^(www|m|music)\\.", "");
		String[] segments = uri.getPath() == null ? new String[0] : uri.getPath().replaceFirst("^/", "").split("/");

		String candidate = null;
		if (host.equals("youtu.be")) {
			candidate = segments.length > 0 ? segments[0] : null;
		}
		else if (YOUTUBE_HOSTS.contains(host)) {
			if (segments.length >= 1 && segments[0].equals("watch")) {
				candidate = queryParam(uri.getRawQuery(), "v");
			}
			else if (segments.length >= 2 && PATH_PREFIXES.contains(segments[0])) {
				candidate = segments[1];
			}
		}
		return Optional.ofNullable(candidate).filter(id -> ID.matcher(id).matches());
	}

	private static String queryParam(String rawQuery, String name) {
		if (rawQuery == null) return null;
		for (String pair : rawQuery.split("&")) {
			int eq = pair.indexOf('=');
			if (eq > 0 && pair.substring(0, eq).equals(name)) return pair.substring(eq + 1);
		}
		return null;
	}
}
