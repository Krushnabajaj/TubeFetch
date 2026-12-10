package com.krushnabajaj.tubefetch.youtube;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Finds the channel in what a person pastes: youtube.com/@handle (with or
 * without /videos after it), a bare @handle, youtube.com/channel/UC..., the bare
 * UC... id, and the older /c/name and /user/name links.
 */
public final class ChannelRefParser {

	private static final Pattern ID = Pattern.compile("UC[A-Za-z0-9_-]{22}");
	private static final Pattern HANDLE = Pattern.compile("@[\\p{L}\\p{N}._-]{3,30}");
	private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{N}._-]{1,100}");

	private ChannelRefParser() {
	}

	public static Optional<ChannelRef> parse(String input) {
		if (input == null || input.isBlank()) return Optional.empty();
		String text = input.trim();
		if (ID.matcher(text).matches()) return Optional.of(new ChannelRef(ChannelRef.Kind.ID, text));
		if (HANDLE.matcher(text).matches()) return Optional.of(new ChannelRef(ChannelRef.Kind.HANDLE, text));

		if (!text.matches("(?i)^[a-z][a-z0-9+.-]*://.*")) text = "https://" + text;
		URI uri;
		try {
			uri = new URI(text);
		}
		catch (URISyntaxException e) {
			return Optional.empty();
		}
		if (uri.getHost() == null) return Optional.empty();
		String host = uri.getHost().toLowerCase(Locale.ROOT).replaceFirst("^(www|m)\\.", "");
		if (!host.equals("youtube.com")) return Optional.empty();

		String[] seg = uri.getPath() == null ? new String[0] : uri.getPath().replaceFirst("^/", "").split("/");
		if (seg.length == 0 || seg[0].isEmpty()) return Optional.empty();
		if (HANDLE.matcher(seg[0]).matches()) return Optional.of(new ChannelRef(ChannelRef.Kind.HANDLE, seg[0]));
		if (seg.length < 2) return Optional.empty();
		return switch (seg[0]) {
			case "channel" -> ID.matcher(seg[1]).matches() ? Optional.of(new ChannelRef(ChannelRef.Kind.ID, seg[1])) : Optional.empty();
			// Old custom /c/ links usually match today's handle.
			case "c" -> NAME.matcher(seg[1]).matches() && HANDLE.matcher("@" + seg[1]).matches()
					? Optional.of(new ChannelRef(ChannelRef.Kind.HANDLE, "@" + seg[1])) : Optional.empty();
			case "user" -> NAME.matcher(seg[1]).matches() ? Optional.of(new ChannelRef(ChannelRef.Kind.USERNAME, seg[1])) : Optional.empty();
			default -> Optional.empty();
		};
	}
}
