package com.krushnabajaj.tubefetch.web;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

import com.krushnabajaj.tubefetch.review.VideoChecklist;
import com.krushnabajaj.tubefetch.tracking.Growth;
import com.krushnabajaj.tubefetch.tracking.Snapshot;
import com.krushnabajaj.tubefetch.tracking.Tracker;
import com.krushnabajaj.tubefetch.youtube.Channel;
import com.krushnabajaj.tubefetch.youtube.ChannelRef;
import com.krushnabajaj.tubefetch.youtube.ChannelRefParser;
import com.krushnabajaj.tubefetch.youtube.DescriptionParser;
import com.krushnabajaj.tubefetch.youtube.Hashtags;
import com.krushnabajaj.tubefetch.youtube.InvalidLinkException;
import com.krushnabajaj.tubefetch.youtube.Video;
import com.krushnabajaj.tubefetch.youtube.VideoIdParser;
import com.krushnabajaj.tubefetch.youtube.VideoService;
import com.krushnabajaj.tubefetch.youtube.YouTubeUnavailableException;

/**
 * The pages. Every page is a plain GET with the input in the URL, so any report
 * can be shared or bookmarked. The search box sends everything to /video, which
 * passes channel links and hashtags on to their own pages.
 */
@Controller
public class PageController {

	private final VideoService videos;
	private final VideoChecklist checklist;
	private final Tracker tracker;
	private final VideoComparer comparer;

	public PageController(VideoService videos, VideoChecklist checklist, Tracker tracker, VideoComparer comparer) {
		this.videos = videos;
		this.checklist = checklist;
		this.tracker = tracker;
		this.comparer = comparer;
	}

	@GetMapping("/")
	public String home(@RequestParam(name = "region", required = false) String region,
			@RequestParam(name = "category", required = false) String category, Model model) {
		String r = Discover.region(region);
		String c = Discover.category(category);
		List<Video> trending = optional(() -> videos.trending(r, c.equals("all") ? null : c), List.of());
		model.addAttribute("examples", Discover.EXAMPLES);
		model.addAttribute("regions", Discover.REGIONS);
		model.addAttribute("categories", Discover.CATEGORIES);
		model.addAttribute("region", r);
		model.addAttribute("regionLabel", Discover.label(Discover.REGIONS, r));
		model.addAttribute("category", c);
		model.addAttribute("trending", trending);
		model.addAttribute("featured", trending.isEmpty() ? null : trending.getFirst());
		return "index";
	}

	@GetMapping("/video")
	public String video(@RequestParam(name = "link", required = false) String link, Model model) {
		model.addAttribute("link", link);
		Optional<String> id = VideoIdParser.parse(link);
		if (id.isEmpty()) return elsewhere(link);
		Video video = videos.byId(id.get());
		tracker.onLookup(video);
		List<Snapshot> history = tracker.history(video.id());
		// The channel and its other uploads are extras: if YouTube fails here, the report still shows.
		Channel channel = optional(() -> videos.channel(video.channelId()), null);
		model.addAttribute("video", video);
		model.addAttribute("checks", checklist.review(video));
		model.addAttribute("channel", channel);
		model.addAttribute("more", channel == null ? List.of() : optional(() -> videos.moreFromChannel(channel, video.id()), List.of()));
		model.addAttribute("chapters", DescriptionParser.chapters(video.description()));
		model.addAttribute("links", DescriptionParser.links(video.description()));
		model.addAttribute("history", history);
		model.addAttribute("growth", Growth.of(history));
		return "video";
	}

	@GetMapping("/channel")
	public String channel(@RequestParam(name = "link", required = false) String link, Model model) {
		model.addAttribute("nav", "channel");
		if (link == null || link.isBlank()) return start("channel", model);
		model.addAttribute("link", link);
		ChannelRef ref = ChannelRefParser.parse(link).orElseThrow(() -> new InvalidLinkException(
				"That doesn't look like a YouTube channel. Paste a link like youtube.com/@handle, or just the @handle."));
		model.addAttribute("report", videos.channelReport(ref));
		return "channel";
	}

	@GetMapping("/hashtag")
	public String hashtag(@RequestParam(name = "tag", required = false) String tag, Model model) {
		model.addAttribute("nav", "hashtag");
		if (tag == null || tag.isBlank()) return start("hashtag", model);
		String t = Hashtags.normalize(tag).orElseThrow(() -> new InvalidLinkException(
				"A hashtag is letters, numbers and underscores, like #cricket or #study_with_me."));
		model.addAttribute("link", "#" + t);
		model.addAttribute("report", videos.hashtag(t));
		return "hashtag";
	}

	@GetMapping("/compare")
	public String compare(@RequestParam(name = "a", required = false) String a,
			@RequestParam(name = "b", required = false) String b, Model model) {
		model.addAttribute("nav", "compare");
		model.addAttribute("a", a);
		model.addAttribute("b", b);
		if ((a == null || a.isBlank()) && (b == null || b.isBlank())) return "compare";
		String idA = VideoIdParser.parse(a).orElseThrow(() -> new InvalidLinkException("The first link isn't a YouTube video link."));
		String idB = VideoIdParser.parse(b).orElseThrow(() -> new InvalidLinkException("The second link isn't a YouTube video link."));
		model.addAttribute("comparison", comparer.compare(videos.byId(idA), videos.byId(idB)));
		return "compare";
	}

	/** The empty form a navbar link opens, before anything has been asked. */
	private String start(String tool, Model model) {
		model.addAttribute("tool", tool);
		return "start";
	}

	@GetMapping("/developers")
	public String developers() {
		return "developers";
	}

	/** The search box takes anything: a channel goes to its report, a #hashtag to the explorer. */
	private static String elsewhere(String text) {
		if (ChannelRefParser.parse(text).isPresent()) {
			return "redirect:" + UriComponentsBuilder.fromPath("/channel").queryParam("link", text.trim()).encode().toUriString();
		}
		if (text != null && text.trim().startsWith("#") && Hashtags.normalize(text).isPresent()) {
			return "redirect:" + UriComponentsBuilder.fromPath("/hashtag").queryParam("tag", Hashtags.normalize(text).get()).encode().toUriString();
		}
		throw new InvalidLinkException("That isn't a YouTube video or channel link, or a #hashtag.");
	}

	private static <T> T optional(Supplier<T> call, T fallback) {
		try {
			T value = call.get();
			return value == null ? fallback : value;
		}
		catch (YouTubeUnavailableException e) {
			return fallback;
		}
	}
}
