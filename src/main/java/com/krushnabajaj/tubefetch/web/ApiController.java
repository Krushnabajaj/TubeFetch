package com.krushnabajaj.tubefetch.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.krushnabajaj.tubefetch.insights.ChannelReport;
import com.krushnabajaj.tubefetch.insights.HashtagReport;
import com.krushnabajaj.tubefetch.review.Check;
import com.krushnabajaj.tubefetch.review.VideoChecklist;
import com.krushnabajaj.tubefetch.tracking.Snapshot;
import com.krushnabajaj.tubefetch.tracking.Tracker;
import com.krushnabajaj.tubefetch.youtube.ChannelRefParser;
import com.krushnabajaj.tubefetch.youtube.Hashtags;
import com.krushnabajaj.tubefetch.youtube.InvalidLinkException;
import com.krushnabajaj.tubefetch.youtube.Video;
import com.krushnabajaj.tubefetch.youtube.VideoIdParser;
import com.krushnabajaj.tubefetch.youtube.VideoService;

/** JSON versions of every page. Errors come back as RFC 9457 problem details. */
@RestController
@RequestMapping("/api")
public class ApiController {

	public record Report(Video video, int tagCharacters, List<Check> checks) {
	}

	public record History(String videoId, List<Snapshot> snapshots) {
	}

	private final VideoService videos;
	private final VideoChecklist checklist;
	private final Tracker tracker;
	private final VideoComparer comparer;

	public ApiController(VideoService videos, VideoChecklist checklist, Tracker tracker, VideoComparer comparer) {
		this.videos = videos;
		this.checklist = checklist;
		this.tracker = tracker;
		this.comparer = comparer;
	}

	@GetMapping("/videos/{id}")
	public Report video(@PathVariable String id) {
		Video video = videos.byId(videoId(id));
		tracker.onLookup(video);
		return new Report(video, video.tagCharacters(), checklist.review(video));
	}

	@GetMapping("/videos/{id}/history")
	public History history(@PathVariable String id) {
		String videoId = videoId(id);
		return new History(videoId, tracker.history(videoId));
	}

	@GetMapping("/channels/{channel}")
	public ChannelReport channel(@PathVariable String channel) {
		return videos.channelReport(ChannelRefParser.parse(channel)
			.orElseThrow(() -> new InvalidLinkException("Use a channel id (UC...) or an @handle.")));
	}

	@GetMapping("/hashtags/{tag}")
	public HashtagReport hashtag(@PathVariable String tag) {
		return videos.hashtag(Hashtags.normalize(tag)
			.orElseThrow(() -> new InvalidLinkException("A hashtag is letters, numbers and underscores.")));
	}

	@GetMapping("/compare")
	public VideoComparer.Comparison compare(@RequestParam String a, @RequestParam String b) {
		return comparer.compare(videos.byId(videoId(a)), videos.byId(videoId(b)));
	}

	private static String videoId(String text) {
		return VideoIdParser.parse(text).orElseThrow(InvalidLinkException::new);
	}
}
