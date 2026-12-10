package com.krushnabajaj.tubefetch.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Applies the rate limit to the routes that call YouTube. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

	private final RateLimiter limiter;

	public WebConfig(RateLimiter limiter) {
		this.limiter = limiter;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new HandlerInterceptor() {
			@Override
			public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
				// Behind the host's proxy, server.forward-headers-strategy makes this the visitor's address.
				limiter.acquire(request.getRemoteAddr());
				return true;
			}
		}).addPathPatterns("/video", "/channel", "/hashtag", "/compare", "/api/**");
	}
}
