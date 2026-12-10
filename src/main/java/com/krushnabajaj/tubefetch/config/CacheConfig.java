package com.krushnabajaj.tubefetch.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/** Caches video lookups (Caffeine, settings in application.properties). */
@Configuration
@EnableCaching
public class CacheConfig {
}
