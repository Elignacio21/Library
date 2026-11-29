package com.github.Ignacio.my_Library_In_Spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MyLibraryInSpringApplication {

	public static void main(String[] args) {
		SpringApplication.run(MyLibraryInSpringApplication.class, args);
	}

}
