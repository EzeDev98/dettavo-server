package com.dettavo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Starts the Dettavo local service. */
@SpringBootApplication
@ConfigurationPropertiesScan
public class DettavoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DettavoApplication.class, args);
	}

}
