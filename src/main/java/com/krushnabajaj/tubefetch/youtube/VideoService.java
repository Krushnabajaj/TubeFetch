package com.krushnabajaj.tubefetch.youtube;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Looks up a video by id. Results are cached for a few minutes,
 * which keeps repeat lookups instant and saves the API's daily quota.
 */
@Service
public class VideoService {

	private final YouTubeClient client;

	public VideoService(YouTubeClient client) {
		this.client = client;
	}

	@Cacheable(cacheNames = "videos")
	public Video byId(String id) {
		return client.findVideo(id).orElseThrow(() -> new VideoNotFoundException(id));
	}
}
