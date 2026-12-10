package com.krushnabajaj.tubefetch.web;

import java.util.List;
import java.util.function.Supplier;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.krushnabajaj.tubefetch.review.VideoChecklist;
import com.krushnabajaj.tubefetch.youtube.Channel;
import com.krushnabajaj.tubefetch.youtube.DescriptionParser;
import com.krushnabajaj.tubefetch.youtube.InvalidLinkException;
import com.krushnabajaj.tubefetch.youtube.Video;
import com.krushnabajaj.tubefetch.youtube.VideoIdParser;
import com.krushnabajaj.tubefetch.youtube.VideoService;
import com.krushnabajaj.tubefetch.youtube.YouTubeUnavailableException;

/** The home page with trending videos, and a video's report at /video?link=... (shareable). */
@Controller
public class PageController {

	private final VideoService videos;
	private final VideoChecklist checklist;

	public PageController(VideoService videos, VideoChecklist checklist) {
		this.videos = videos;
		this.checklist = checklist;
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
		String id = VideoIdParser.parse(link).orElseThrow(InvalidLinkException::new);
		Video video = videos.byId(id);
		// The channel and its other uploads are extras: if YouTube fails here, the report still shows.
		Channel channel = optional(() -> videos.channel(video.channelId()), null);
		model.addAttribute("video", video);
		model.addAttribute("checks", checklist.review(video));
		model.addAttribute("channel", channel);
		model.addAttribute("more", channel == null ? List.of() : optional(() -> videos.moreFromChannel(channel, id), List.of()));
		model.addAttribute("chapters", DescriptionParser.chapters(video.description()));
		model.addAttribute("links", DescriptionParser.links(video.description()));
		return "video";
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
