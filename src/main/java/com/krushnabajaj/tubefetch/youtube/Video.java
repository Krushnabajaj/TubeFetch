package com.krushnabajaj.tubefetch.youtube;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/**
 * One video as TubeFetch shows it. Counts are null when the owner hides them
 * (YouTube leaves likes out when they are hidden).
 */
public record Video(
		String id,
		String title,
		String description,
		String channelTitle,
		String channelId,
		Instant publishedAt,
		List<String> tags,
		List<Thumbnail> thumbnails,
		String categoryId,
		Duration duration,
		Long views,
		Long likes,
		Long comments,
		boolean hd,
		boolean captions) {

	public Video {
		tags = tags == null ? List.of() : List.copyOf(tags);
		thumbnails = thumbnails == null ? List.of()
				: thumbnails.stream().sorted(Comparator.comparingInt(Thumbnail::width)).toList();
		description = description == null ? "" : description;
	}

	public String url() {
		return "https://www.youtube.com/watch?v=" + id;
	}

	public String channelUrl() {
		return "https://www.youtube.com/channel/" + channelId;
	}

	/** The sharpest thumbnail YouTube has for the video. */
	public String thumbnailUrl() {
		return thumbnails.isEmpty() ? null : thumbnails.getLast().url();
	}

	/** A mid-size thumbnail for cards, so grids do not load 1280px images. */
	public String cardThumbnailUrl() {
		return thumbnails.stream().filter(t -> t.width() >= 320).findFirst().map(Thumbnail::url).orElse(thumbnailUrl());
	}

	public String category() {
		return Categories.name(categoryId);
	}

	/**
	 * Characters the tags use against YouTube's 500-character limit: each tag,
	 * plus 2 for the quotes YouTube adds around tags with spaces, plus the
	 * commas between tags.
	 */
	public int tagCharacters() {
		int total = Math.max(0, tags.size() - 1);
		for (String tag : tags) total += tag.length() + (tag.contains(" ") ? 2 : 0);
		return total;
	}
}
