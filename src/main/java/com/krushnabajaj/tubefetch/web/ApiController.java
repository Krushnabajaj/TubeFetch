package com.krushnabajaj.tubefetch.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krushnabajaj.tubefetch.review.Check;
import com.krushnabajaj.tubefetch.review.VideoChecklist;
import com.krushnabajaj.tubefetch.youtube.InvalidLinkException;
import com.krushnabajaj.tubefetch.youtube.Video;
import com.krushnabajaj.tubefetch.youtube.VideoIdParser;
import com.krushnabajaj.tubefetch.youtube.VideoService;

/** JSON version of a report: GET /api/videos/{id}. Errors come back as RFC 9457 problem details. */
@RestController
@RequestMapping("/api")
public class ApiController {

	public record Report(Video video, int tagCharacters, List<Check> checks) {
	}

	private final VideoService videos;
	private final VideoChecklist checklist;

	public ApiController(VideoService videos, VideoChecklist checklist) {
		this.videos = videos;
		this.checklist = checklist;
	}

	@GetMapping("/videos/{id}")
	public Report video(@PathVariable String id) {
		String videoId = VideoIdParser.parse(id).orElseThrow(InvalidLinkException::new);
		Video video = videos.byId(videoId);
		return new Report(video, video.tagCharacters(), checklist.review(video));
	}
}
