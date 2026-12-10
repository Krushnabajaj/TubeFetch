package com.krushnabajaj.tubefetch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TubeFetchApplication {

	public static void main(String[] args) {
		SpringApplication.run(TubeFetchApplication.class, args);
	}
}
