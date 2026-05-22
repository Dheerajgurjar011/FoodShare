package com.foodshare.foodshare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableScheduling
@EnableAsync
public class FoodshareApplication {

	public static void main(String[] args) {
		
		/*System.out.println(new BCryptPasswordEncoder().encode("admin123"));
		 * 
		 * this is for data store of admin in database 
        */
		SpringApplication.run(FoodshareApplication.class, args);
	}
}