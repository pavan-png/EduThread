package com.forumfrontier;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ForumFrontierApplication {
    public static void main(String[] args) {
        SpringApplication.run(ForumFrontierApplication.class, args);
    }
}
