package com.doctorbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.doctorbooking.repository")
@ComponentScan(basePackages = "com.doctorbooking")
public class DoctorbookingApplication {

	public static void main(String[] args) {
		SpringApplication.run(DoctorbookingApplication.class, args);
	}

}
