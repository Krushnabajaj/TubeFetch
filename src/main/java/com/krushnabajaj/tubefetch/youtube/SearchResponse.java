package com.krushnabajaj.tubefetch.youtube;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** The part of a "search.list" response that TubeFetch reads: the video ids. */
@JsonIgnoreProperties(ignoreUnknown = true)
record SearchResponse(List<Item> items) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Item(Id id) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Id(String videoId) {
	}
}
