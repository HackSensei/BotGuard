package com.grid07.internassignment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InternAssignmentApplication {

    public static void main(String[] args) {
        SpringApplication.run(InternAssignmentApplication.class, args);
    }

}
