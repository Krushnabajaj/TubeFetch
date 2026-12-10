package com.krushnabajaj.tubefetch.tracking;

import java.time.Instant;

/** A video's public counts at one moment. A count is null when the owner hides it. */
public record Snapshot(Instant takenAt, Long views, Long likes, Long comments) {
}
