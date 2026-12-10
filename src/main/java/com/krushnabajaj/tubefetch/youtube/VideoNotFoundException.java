package com.krushnabajaj.tubefetch.youtube;

/** YouTube has no public video with this id (deleted, private or mistyped). */
public class VideoNotFoundException extends RuntimeException {

	private final String videoId;

	public VideoNotFoundException(String videoId) {
		super("No public video has the id " + videoId + ". It may be private, deleted or mistyped.");
		this.videoId = videoId;
	}

	public String videoId() {
		return videoId;
	}
}
