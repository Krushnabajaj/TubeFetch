-- Runs on every start (spring.sql.init.mode=always); written to work on both H2 and PostgreSQL.
CREATE TABLE IF NOT EXISTS tracked_video (
	id          VARCHAR(11)  PRIMARY KEY,
	title       VARCHAR(300) NOT NULL,
	first_seen  TIMESTAMP WITH TIME ZONE NOT NULL,
	last_viewed TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS video_snapshot (
	video_id VARCHAR(11) NOT NULL,
	taken_at TIMESTAMP WITH TIME ZONE NOT NULL,
	views    BIGINT,
	likes    BIGINT,
	comments BIGINT,
	PRIMARY KEY (video_id, taken_at)
);

CREATE INDEX IF NOT EXISTS tracked_video_last_viewed ON tracked_video (last_viewed);
