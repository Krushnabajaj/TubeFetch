package com.krushnabajaj.tubefetch.web;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import com.krushnabajaj.tubefetch.youtube.ChannelNotFoundException;
import com.krushnabajaj.tubefetch.youtube.InvalidLinkException;
import com.krushnabajaj.tubefetch.youtube.VideoNotFoundException;
import com.krushnabajaj.tubefetch.youtube.YouTubeUnavailableException;

/** Turns lookup problems into a friendly page with the right HTTP status. */
@ControllerAdvice(assignableTypes = PageController.class)
public class PageErrors {

	@ExceptionHandler(InvalidLinkException.class)
	ModelAndView invalidLink(InvalidLinkException e) {
		return page(HttpStatus.BAD_REQUEST, "We couldn't read that", e.getMessage());
	}

	@ExceptionHandler(VideoNotFoundException.class)
	ModelAndView notFound(VideoNotFoundException e) {
		return page(HttpStatus.NOT_FOUND, "Video not found", e.getMessage());
	}

	@ExceptionHandler(ChannelNotFoundException.class)
	ModelAndView channelNotFound(ChannelNotFoundException e) {
		return page(HttpStatus.NOT_FOUND, "Channel not found", e.getMessage());
	}

	@ExceptionHandler(YouTubeUnavailableException.class)
	ModelAndView unavailable(YouTubeUnavailableException e) {
		return page(HttpStatus.SERVICE_UNAVAILABLE, "YouTube isn't answering", e.getMessage());
	}

	@ExceptionHandler(TooManyRequestsException.class)
	ModelAndView tooMany(TooManyRequestsException e, HttpServletResponse response) {
		response.setHeader("Retry-After", String.valueOf(e.retryAfterSeconds()));
		return page(HttpStatus.TOO_MANY_REQUESTS, "Slow down a little", e.getMessage());
	}

	private static ModelAndView page(HttpStatus status, String heading, String message) {
		ModelAndView mav = new ModelAndView("error");
		mav.setStatus(status);
		mav.addObject("status", status.value());
		mav.addObject("heading", heading);
		mav.addObject("message", message);
		return mav;
	}
}
