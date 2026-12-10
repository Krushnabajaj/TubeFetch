package com.krushnabajaj.tubefetch.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Turns on the background job that re-checks tracked videos. */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
