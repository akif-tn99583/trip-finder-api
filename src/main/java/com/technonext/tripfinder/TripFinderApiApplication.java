package com.technonext.tripfinder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class TripFinderApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(TripFinderApiApplication.class, args);
	}

}
