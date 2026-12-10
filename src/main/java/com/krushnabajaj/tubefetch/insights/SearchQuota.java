package com.krushnabajaj.tubefetch.insights;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.krushnabajaj.tubefetch.youtube.YouTubeUnavailableException;

/**
 * A search costs 100 of the API's 10,000 daily units, so the app allows a fixed
 * number per day. YouTube resets the quota at midnight Pacific time; so does this.
 */
@Component
public class SearchQuota {

	private static final ZoneId PACIFIC = ZoneId.of("America/Los_Angeles");

	private final int dailyLimit;
	private final Clock clock;
	private LocalDate day;
	private int used;

	public SearchQuota(@Value("${tubefetch.hashtags.daily-limit:60}") int dailyLimit, Clock clock) {
		this.dailyLimit = dailyLimit;
		this.clock = clock;
	}

	public synchronized void take() {
		LocalDate today = LocalDate.now(clock.withZone(PACIFIC));
		if (!today.equals(day)) {
			day = today;
			used = 0;
		}
		if (used >= dailyLimit) {
			throw new YouTubeUnavailableException("New hashtag lookups are used up for today, because each one costs a lot of "
					+ "YouTube's free quota. Hashtags someone looked up in the last 6 hours still open. Try again tomorrow.");
		}
		used++;
	}
}
