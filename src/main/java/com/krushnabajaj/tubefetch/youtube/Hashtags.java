package com.krushnabajaj.tubefetch.youtube;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reading hashtags: what a person types into the explorer, and the ones in a title or description. */
public final class Hashtags {

	private static final Pattern TAG = Pattern.compile("[\\p{L}\\p{M}\\p{N}_]{1,60}");
	private static final Pattern IN_TEXT = Pattern.compile("(?<![\\p{L}\\p{M}\\p{N}_&/])#([\\p{L}\\p{M}\\p{N}_]{1,60})");

	private Hashtags() {
	}

	/** "#Cricket", "cricket " and "  #cricket" all become "cricket". */
	public static Optional<String> normalize(String input) {
		if (input == null) return Optional.empty();
		String t = input.trim();
		if (t.startsWith("#")) t = t.substring(1);
		return TAG.matcher(t).matches() ? Optional.of(t.toLowerCase(Locale.ROOT)) : Optional.empty();
	}

	/** Each hashtag once, lower-cased, in the order it first appears. */
	public static Set<String> in(String text) {
		Set<String> tags = new LinkedHashSet<>();
		if (text == null) return tags;
		Matcher m = IN_TEXT.matcher(text);
		while (m.find()) tags.add(m.group(1).toLowerCase(Locale.ROOT));
		return tags;
	}
}
