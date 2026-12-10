package com.krushnabajaj.tubefetch.youtube;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** The parts of the YouTube Data API "videos.list" response that TubeFetch reads. */
@JsonIgnoreProperties(ignoreUnknown = true)
record VideoListResponse(List<Item> items) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Item(String id, Snippet snippet, Statistics statistics, ContentDetails contentDetails) {

		Video toVideo() {
			Snippet s = snippet != null ? snippet : new Snippet(null, null, null, null, null, null, null);
			Statistics st = statistics != null ? statistics : new Statistics(null, null, null);
			ContentDetails cd = contentDetails != null ? contentDetails : new ContentDetails(null, null, null);
			return new Video(id, s.title(), s.description(), s.channelTitle(), s.channelId(), s.publishedAt(), s.tags(),
					s.bestThumbnail(), cd.parsedDuration(), st.viewCount(), st.likeCount(), st.commentCount(),
					"hd".equalsIgnoreCase(cd.definition()), "true".equalsIgnoreCase(cd.caption()));
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Snippet(String title, String description, String channelId, String channelTitle, Instant publishedAt,
			List<String> tags, Map<String, Thumbnail> thumbnails) {

		/** The sharpest thumbnail YouTube has for the video. */
		String bestThumbnail() {
			if (thumbnails == null) return null;
			for (String size : List.of("maxres", "standard", "high", "medium", "default")) {
				Thumbnail t = thumbnails.get(size);
				if (t != null && t.url() != null) return t.url();
			}
			return null;
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Thumbnail(String url) {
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
