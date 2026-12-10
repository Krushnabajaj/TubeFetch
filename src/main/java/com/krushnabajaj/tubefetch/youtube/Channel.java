package com.krushnabajaj.tubefetch.youtube;

/** The channel behind a video. Subscribers is null when the owner hides the count. */
public record Channel(String id, String title, String handle, String avatarUrl, Long subscribers, Long videoCount,
		Long views, String uploadsPlaylistId) {

	public String url() {
		return handle != null && handle.startsWith("@") ? "https://www.youtube.com/" + handle
				: "https://www.youtube.com/channel/" + id;
	}
}
