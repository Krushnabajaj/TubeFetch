package com.krushnabajaj.tubefetch.youtube;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.krushnabajaj.tubefetch.youtube.VideoListResponse.Thumb;

class VideoListResponseTest {

	@Test
	void keepsOnlyTheDocumentedThumbnailSizesSmallestFirst() {
		Map<String, Thumb> thumbs = new LinkedHashMap<>();
		thumbs.put("maxres", new Thumb("https://i.ytimg.com/vi/x/maxresdefault.jpg", 1280, 720));
		thumbs.put("fhd", new Thumb("https://i.ytimg.com/vi/x/fhddefault.jpg", 1920, 1080));
		thumbs.put("default", new Thumb("https://i.ytimg.com/vi/x/default.jpg", 120, 90));
		thumbs.put("high", new Thumb("https://i.ytimg.com/vi/x/hqdefault.jpg", 480, 360));

		assertThat(VideoListResponse.toThumbnails(thumbs)).extracting(Thumbnail::size)
			.containsExactly("default", "high", "maxres");
	}
}
