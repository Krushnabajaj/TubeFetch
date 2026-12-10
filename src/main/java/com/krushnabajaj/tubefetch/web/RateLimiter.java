package com.krushnabajaj.tubefetch.web;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.krushnabajaj.tubefetch.config.RateLimitProperties;

/**
 * Fixed-window limit per visitor, kept in memory. It protects the YouTube API's
 * daily quota on the public demo; one instance is all this app runs on.
 */
@Component
public class RateLimiter {

	private record Window(Instant start, int count) {
	}

	private final Map<String, Window> windows = new ConcurrentHashMap<>();
	private final RateLimitProperties props;
	private final Clock clock;

	public RateLimiter(RateLimitProperties props, Clock clock) {
		this.props = props;
		this.clock = clock;
	}

	/** Counts one request for this visitor, or throws if they are over the limit. */
	public void acquire(String visitor) {
		Instant now = clock.instant();
		Window w = windows.compute(visitor, (key, old) ->
				old == null || !now.isBefore(old.start().plus(props.window())) ? new Window(now, 1) : new Window(old.start(), old.count() + 1));
		if (w.count() > props.requests()) {
			long retry = Math.max(1, java.time.Duration.between(now, w.start().plus(props.window())).toSeconds());
			throw new TooManyRequestsException(retry);
		}
		if (windows.size() > 10_000) windows.values().removeIf(x -> !now.isBefore(x.start().plus(props.window())));
	}
}
