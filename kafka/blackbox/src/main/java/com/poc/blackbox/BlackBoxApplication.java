package com.poc.blackbox;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BlackBoxApplication {

    public static void main(String[] args) {
        SpringApplication.run(BlackBoxApplication.class, args);
    }
}
