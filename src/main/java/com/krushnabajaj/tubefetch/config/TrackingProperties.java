package com.krushnabajaj.tubefetch.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Growth tracking: how often tracked videos are re-checked, the smallest gap
 * between two snapshots, how long a video stays tracked after its last visit,
 * and how many videos are tracked at most.
 */
@ConfigurationProperties("tubefetch.tracking")
public record TrackingProperties(Duration refreshEvery, Duration minGap, Duration keepFor, int maxVideos) {
}
