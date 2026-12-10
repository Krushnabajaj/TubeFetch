package com.krushnabajaj.tubefetch.tracking;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Tracked videos and their snapshots, in plain SQL that runs on PostgreSQL and H2. */
@Repository
public class SnapshotRepository {

	private static final int MAX_POINTS = 500;

	private final JdbcClient jdbc;

	public SnapshotRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** Marks a video as looked at now, adding it to the tracked list the first time. */
	public void touch(String videoId, String title, Instant now) {
		String t = title == null ? "" : title.length() > 300 ? title.substring(0, 300) : title;
		int updated = jdbc.sql("UPDATE tracked_video SET last_viewed = :now, title = :title WHERE id = :id")
			.param("now", odt(now)).param("title", t).param("id", videoId).update();
		if (updated > 0) return;
		try {
			jdbc.sql("INSERT INTO tracked_video (id, title, first_seen, last_viewed) VALUES (:id, :title, :now, :now)")
				.param("id", videoId).param("title", t).param("now", odt(now)).update();
		}
		catch (DuplicateKeyException e) {
			// Another request added it a moment ago: nothing to do.
		}
	}

	public Optional<Instant> latestSnapshot(String videoId) {
		return jdbc.sql("SELECT MAX(taken_at) FROM video_snapshot WHERE video_id = :id")
			.param("id", videoId)
			.query((rs, n) -> rs.getObject(1, OffsetDateTime.class))
			.list().stream().filter(Objects::nonNull).findFirst().map(OffsetDateTime::toInstant);
	}

	public void add(String videoId, Snapshot s) {
		try {
			jdbc.sql("INSERT INTO video_snapshot (video_id, taken_at, views, likes, comments) VALUES (:id, :at, :views, :likes, :comments)")
				.param("id", videoId).param("at", odt(s.takenAt()))
				.param("views", s.views()).param("likes", s.likes()).param("comments", s.comments())
				.update();
		}
		catch (DuplicateKeyException e) {
			// Same video, same instant: already recorded.
		}
	}

	/** The newest snapshots, oldest first. */
	public List<Snapshot> history(String videoId) {
		List<Snapshot> newestFirst = jdbc.sql("""
				SELECT taken_at, views, likes, comments FROM video_snapshot
				WHERE video_id = :id ORDER BY taken_at DESC LIMIT :max""")
			.param("id", videoId).param("max", MAX_POINTS)
			.query(SnapshotRepository::snapshot).list();
		List<Snapshot> points = new ArrayList<>(newestFirst);
		Collections.reverse(points);
		return points;
	}

	/** Videos someone looked at since the given time, most recent first. */
	public List<String> activeSince(Instant since, int max) {
		return jdbc.sql("SELECT id FROM tracked_video WHERE last_viewed >= :since ORDER BY last_viewed DESC LIMIT :max")
			.param("since", odt(since)).param("max", max)
			.query(String.class).list();
	}

	/** Stops tracking videos nobody has opened since the cut-off, and drops their history. */
	public void forgetUnvisitedSince(Instant cutoff) {
		jdbc.sql("DELETE FROM tracked_video WHERE last_viewed < :cutoff").param("cutoff", odt(cutoff)).update();
		jdbc.sql("DELETE FROM video_snapshot WHERE video_id NOT IN (SELECT id FROM tracked_video)").update();
	}

	public int trackedCount() {
		return jdbc.sql("SELECT COUNT(*) FROM tracked_video").query(Integer.class).single();
	}

	private static Snapshot snapshot(ResultSet rs, int row) throws SQLException {
		return new Snapshot(rs.getObject("taken_at", OffsetDateTime.class).toInstant(), rs.getObject("views", Long.class),
				rs.getObject("likes", Long.class), rs.getObject("comments", Long.class));
	}

	private static OffsetDateTime odt(Instant t) {
		return t.atOffset(ZoneOffset.UTC);
	}
}
