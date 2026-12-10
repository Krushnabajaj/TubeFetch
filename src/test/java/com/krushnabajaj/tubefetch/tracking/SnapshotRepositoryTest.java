package com.krushnabajaj.tubefetch.tracking;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

/** Runs the real schema.sql and SQL against an in-memory H2 database. */
class SnapshotRepositoryTest {

	private EmbeddedDatabase db;
	private SnapshotRepository repo;
	private final Instant t0 = Instant.parse("2026-03-10T00:00:00Z");

	@BeforeEach
	void setUp() {
		db = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.H2).addScript("schema.sql").build();
		repo = new SnapshotRepository(JdbcClient.create(db));
	}

	@AfterEach
	void tearDown() {
		db.shutdown();
	}

	@Test
	void keepsHistoryOldestFirst() {
		repo.touch("abcDEF12345", "Title", t0);
		repo.add("abcDEF12345", new Snapshot(t0.plusSeconds(7200), 200L, 20L, 2L));
		repo.add("abcDEF12345", new Snapshot(t0, 100L, 10L, null));
		repo.add("abcDEF12345", new Snapshot(t0, 100L, 10L, null)); // same instant twice: ignored

		assertThat(repo.history("abcDEF12345")).extracting(Snapshot::views).containsExactly(100L, 200L);
		assertThat(repo.history("abcDEF12345").getFirst().comments()).isNull();
		assertThat(repo.latestSnapshot("abcDEF12345")).contains(t0.plusSeconds(7200));
		assertThat(repo.latestSnapshot("zzzzzzzzzzz")).isEmpty();
	}

	@Test
	void listsRecentlyViewedVideosAndForgetsOldOnes() {
		repo.touch("aaaaaaaaaaa", "Old", t0);
		repo.touch("bbbbbbbbbbb", "New", t0.plus(Duration.ofDays(40)));
		repo.touch("aaaaaaaaaaa", "Old, renamed", t0.plus(Duration.ofDays(1))); // a second visit updates, never duplicates
		repo.add("aaaaaaaaaaa", new Snapshot(t0, 1L, null, null));

		assertThat(repo.trackedCount()).isEqualTo(2);
		assertThat(repo.activeSince(t0.plus(Duration.ofDays(10)), 10)).containsExactly("bbbbbbbbbbb");

		repo.forgetUnvisitedSince(t0.plus(Duration.ofDays(10)));
		assertThat(repo.trackedCount()).isEqualTo(1);
		assertThat(repo.history("aaaaaaaaaaa")).isEmpty();
	}
}
