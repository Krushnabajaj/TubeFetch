package com.krushnabajaj.tubefetch.youtube;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** The parts of "channels.list" and "playlistItems.list" responses that TubeFetch reads. */
@JsonIgnoreProperties(ignoreUnknown = true)
record ChannelListResponse(List<Item> items) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Item(String id, Snippet snippet, Statistics statistics, ContentDetails contentDetails) {

		Channel toChannel() {
			Snippet s = snippet != null ? snippet : new Snippet(null, null, null);
			Statistics st = statistics != null ? statistics : new Statistics(null, false, null, null);
			List<Thumbnail> avatars = VideoListResponse.toThumbnails(s.thumbnails());
			String avatar = avatars.stream().filter(t -> t.width() >= 88).findFirst()
				.or(() -> avatars.stream().findFirst()).map(Thumbnail::url).orElse(null);
			String uploads = contentDetails != null && contentDetails.relatedPlaylists() != null
					? contentDetails.relatedPlaylists().uploads() : null;
			return new Channel(id, s.title(), s.customUrl(), avatar, st.hiddenSubscriberCount() ? null : st.subscriberCount(),
					st.videoCount(), st.viewCount(), uploads);
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Snippet(String title, String customUrl, Map<String, VideoListResponse.Thumb> thumbnails) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Statistics(Long subscriberCount, boolean hiddenSubscriberCount, Long videoCount, Long viewCount) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record ContentDetails(RelatedPlaylists relatedPlaylists) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record RelatedPlaylists(String uploads) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record PlaylistItems(List<PlaylistItem> items) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record PlaylistItem(PlaylistItemDetails contentDetails) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record PlaylistItemDetails(String videoId) {
	}
}
