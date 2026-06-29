package com.example.competitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class CompetitorApplication {

	public static void main(String[] args) {
		SpringApplication.run(CompetitorApplication.class, args);
	}

}
