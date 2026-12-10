package com.krushnabajaj.tubefetch.youtube;

import java.util.Locale;

/** A way to name a channel: its UC... id, its @handle, or an old /user/ name. */
public record ChannelRef(Kind kind, String value) {

	public enum Kind {
		ID, HANDLE, USERNAME
	}

	/** Cache key: handles and user names are case-insensitive on YouTube, ids are not. */
	public String key() {
		return kind + ":" + (kind == Kind.ID ? value : value.toLowerCase(Locale.ROOT));
	}
}
