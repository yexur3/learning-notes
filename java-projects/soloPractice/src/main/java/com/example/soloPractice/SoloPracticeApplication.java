package com.example.soloPractice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class SoloPracticeApplication {

	public static void main(String[] args) {
		SpringApplication.run(SoloPracticeApplication.class, args);
	}

}
