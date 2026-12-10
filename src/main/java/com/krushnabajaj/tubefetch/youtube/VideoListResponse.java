package com.krushnabajaj.tubefetch.youtube;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** The parts of the YouTube Data API "videos.list" response that TubeFetch reads. */
@JsonIgnoreProperties(ignoreUnknown = true)
record VideoListResponse(List<Item> items) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Item(String id, Snippet snippet, Statistics statistics, ContentDetails contentDetails) {

		Video toVideo() {
			Snippet s = snippet != null ? snippet : new Snippet(null, null, null, null, null, null, null, null);
			Statistics st = statistics != null ? statistics : new Statistics(null, null, null);
			ContentDetails cd = contentDetails != null ? contentDetails : new ContentDetails(null, null, null);
			return new Video(id, s.title(), s.description(), s.channelTitle(), s.channelId(), s.publishedAt(), s.tags(),
					toThumbnails(s.thumbnails()), s.categoryId(), cd.parsedDuration(), st.viewCount(), st.likeCount(),
					st.commentCount(), "hd".equalsIgnoreCase(cd.definition()), "true".equalsIgnoreCase(cd.caption()));
		}
	}

	/**
	 * The documented sizes, smallest first. YouTube has started listing extra sizes (such as "fhd")
	 * whose image is missing for many videos, so anything else is skipped.
	 */
	static final List<String> SIZES = List.of("default", "medium", "high", "standard", "maxres");

	static List<Thumbnail> toThumbnails(Map<String, Thumb> thumbs) {
		List<Thumbnail> out = new ArrayList<>();
		if (thumbs != null) {
			for (String size : SIZES) {
				Thumb t = thumbs.get(size);
				if (t != null && t.url() != null) out.add(new Thumbnail(size, t.url(), t.width(), t.height()));
			}
		}
		return out;
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Snippet(String title, String description, String channelId, String channelTitle, Instant publishedAt,
			List<String> tags, Map<String, Thumb> thumbnails, String categoryId) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Thumb(String url, int width, int height) {
	}

	/** YouTube sends counts as strings; Jackson reads them into numbers. */
	@JsonIgnoreProperties(ignoreUnknown = true)
	record Statistics(Long viewCount, Long likeCount, Long commentCount) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record ContentDetails(String duration, String definition, String caption) {

		/** ISO 8601 length, e.g. PT4M13S. Null for live streams and anything unreadable. */
		Duration parsedDuration() {
			if (duration == null) return null;
			try {
				Duration d = Duration.parse(duration);
				return d.isZero() ? null : d;
			}
			catch (DateTimeParseException e) {
				return null;
			}
		}
	}
}
