package com.example.jobQ;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class JobQApp {
    public static void main(final String[] args) {
        SpringApplication.run(JobQApp.class, args);
    }

    @GetMapping("/")
    public String index() {
        return "Welcome to jobQ!";
    }
}
