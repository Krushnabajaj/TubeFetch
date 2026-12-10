package com.krushnabajaj.tubefetch.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.krushnabajaj.tubefetch.review.VideoChecklist;
import com.krushnabajaj.tubefetch.youtube.InvalidLinkException;
import com.krushnabajaj.tubefetch.youtube.Video;
import com.krushnabajaj.tubefetch.youtube.VideoIdParser;
import com.krushnabajaj.tubefetch.youtube.VideoService;

/** The two pages: the home page and a video's report at /video?link=... (shareable). */
@Controller
public class PageController {

	private final VideoService videos;
	private final VideoChecklist checklist;

	public PageController(VideoService videos, VideoChecklist checklist) {
		this.videos = videos;
		this.checklist = checklist;
	}

	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("examples", Examples.ALL);
		return "index";
	}

	@GetMapping("/video")
	public String video(@RequestParam(name = "link", required = false) String link, Model model) {
		model.addAttribute("link", link);
		String id = VideoIdParser.parse(link).orElseThrow(InvalidLinkException::new);
		Video video = videos.byId(id);
		model.addAttribute("video", video);
		model.addAttribute("checks", checklist.review(video));
		return "video";
	}
}
