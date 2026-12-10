package com.krushnabajaj.tubefetch.youtube;

/** YouTube could not answer: no key, quota used up, or the API is down or slow. */
public class YouTubeUnavailableException extends RuntimeException {

	public YouTubeUnavailableException(String message) {
		super(message);
	}
}
