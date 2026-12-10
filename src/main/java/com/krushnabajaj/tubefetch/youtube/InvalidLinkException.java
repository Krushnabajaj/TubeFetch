package com.krushnabajaj.tubefetch.youtube;

/** The text pasted has no YouTube video id in it. */
public class InvalidLinkException extends RuntimeException {

	public InvalidLinkException() {
		super("That doesn't look like a YouTube video link.");
	}

	public InvalidLinkException(String message) {
		super(message);
	}
}
