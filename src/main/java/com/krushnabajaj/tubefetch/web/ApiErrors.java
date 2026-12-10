package com.krushnabajaj.tubefetch.web;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.krushnabajaj.tubefetch.youtube.ChannelNotFoundException;
import com.krushnabajaj.tubefetch.youtube.InvalidLinkException;
import com.krushnabajaj.tubefetch.youtube.VideoNotFoundException;
import com.krushnabajaj.tubefetch.youtube.YouTubeUnavailableException;

/** The same problems as PageErrors, as JSON problem details for the API. */
@RestControllerAdvice(assignableTypes = ApiController.class)
public class ApiErrors {

	@ExceptionHandler(InvalidLinkException.class)
	ProblemDetail invalidLink(InvalidLinkException e) {
		return problem(HttpStatus.BAD_REQUEST, "Invalid input", e.getMessage());
	}

	@ExceptionHandler(VideoNotFoundException.class)
	ProblemDetail notFound(VideoNotFoundException e) {
		return problem(HttpStatus.NOT_FOUND, "Video not found", e.getMessage());
	}

	@ExceptionHandler(ChannelNotFoundException.class)
	ProblemDetail channelNotFound(ChannelNotFoundException e) {
		return problem(HttpStatus.NOT_FOUND, "Channel not found", e.getMessage());
	}

	@ExceptionHandler(YouTubeUnavailableException.class)
	ProblemDetail unavailable(YouTubeUnavailableException e) {
		return problem(HttpStatus.SERVICE_UNAVAILABLE, "YouTube unavailable", e.getMessage());
	}

	@ExceptionHandler(TooManyRequestsException.class)
	ResponseEntity<ProblemDetail> tooMany(TooManyRequestsException e) {
		return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
			.header(HttpHeaders.RETRY_AFTER, String.valueOf(e.retryAfterSeconds()))
			.body(problem(HttpStatus.TOO_MANY_REQUESTS, "Too many requests", e.getMessage()));
	}

	private static ProblemDetail problem(HttpStatus status, String title, String detail) {
		ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detail);
		p.setTitle(title);
		return p;
	}
}
