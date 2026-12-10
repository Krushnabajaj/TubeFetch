package com.krushnabajaj.tubefetch.tracking;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.krushnabajaj.tubefetch.config.TrackingProperties;
import com.krushnabajaj.tubefetch.youtube.Video;
import com.krushnabajaj.tubefetch.youtube.YouTubeClient;
import com.krushnabajaj.tubefetch.youtube.YouTubeUnavailableException;

/**
 * Builds each video's growth history. A snapshot is saved when someone opens a
 * report, and a background job re-checks every video opened in the last month,
 * 50 to a call (1 quota unit per 50 videos). Tracking is a nicety: if the
 * database fails, the report still shows.
 */
@Service
public class Tracker {

	private static final Logger log = LoggerFactory.getLogger(Tracker.class);
	private static final int BATCH = 50;

	private final SnapshotRepository repo;
	private final YouTubeClient client;
	private final TrackingProperties props;
	private final Clock clock;

	public Tracker(SnapshotRepository repo, YouTubeClient client, TrackingProperties props, Clock clock) {
		this.repo = repo;
		this.client = client;
		this.props = props;
		this.clock = clock;
	}

	/** Called when a report is opened. */
	public void onLookup(Video video) {
		try {
			Instant now = clock.instant();
			repo.touch(video.id(), video.title(), now);
			recordIfDue(video, now);
		}
		catch (DataAccessException e) {
			log.warn("Could not record a snapshot for {}: {}", video.id(), e.getMostSpecificCause().getMessage());
		}
	}

	public List<Snapshot> history(String videoId) {
		try {
			return repo.history(videoId);
		}
		catch (DataAccessException e) {
			log.warn("Could not read the history of {}: {}", videoId, e.getMostSpecificCause().getMessage());
			return List.of();
		}
	}

	@Scheduled(fixedDelayString = "${tubefetch.tracking.refresh-every}", initialDelayString = "${tubefetch.tracking.refresh-every}")
	public void refresh() {
		Instant now = clock.instant();
		try {
			List<String> ids = repo.activeSince(now.minus(props.keepFor()), props.maxVideos());
			int saved = 0;
			for (int i = 0; i < ids.size(); i += BATCH) {
				for (Video v : client.findVideos(ids.subList(i, Math.min(ids.size(), i + BATCH)))) {
					if (recordIfDue(v, now)) saved++;
				}
			}
			repo.forgetUnvisitedSince(now.minus(props.keepFor()));
			log.info("Tracking refresh: {} videos checked, {} snapshots saved", ids.size(), saved);
		}
		catch (YouTubeUnavailableException e) {
			log.warn("Tracking refresh stopped: {}", e.getMessage());
		}
		catch (DataAccessException e) {
			log.warn("Tracking refresh failed: {}", e.getMostSpecificCause().getMessage());
		}
	}

	private boolean recordIfDue(Video v, Instant now) {
		Optional<Instant> last = repo.latestSnapshot(v.id());
		if (last.isPresent() && now.isBefore(last.get().plus(props.minGap()))) return false;
		repo.add(v.id(), new Snapshot(now, v.views(), v.likes(), v.comments()));
		return true;
	}
}
