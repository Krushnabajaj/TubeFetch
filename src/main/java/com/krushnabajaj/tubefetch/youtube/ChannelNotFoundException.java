package com.krushnabajaj.tubefetch.youtube;

public class ChannelNotFoundException extends RuntimeException {

	public ChannelNotFoundException() {
		super("No channel matches that link. Check the @handle, or copy the link from the channel's page.");
	}
}
