package com.krushnabajaj.tubefetch.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpConfig {

	/** HTTP client for the YouTube Data API, with timeouts so a slow API never hangs a page. */
	@Bean
	RestClient youTubeRestClient(RestClient.Builder builder, YouTubeProperties props) {
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(props.timeout());
		factory.setReadTimeout(props.timeout());
		return builder.baseUrl(props.baseUrl().toString()).requestFactory(factory).build();
	}

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}
}
