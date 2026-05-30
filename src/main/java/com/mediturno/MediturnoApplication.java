package com.mediturno;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class MediturnoApplication {
    public static void main(String[] args) {
        SpringApplication.run(MediturnoApplication.class, args);
    }
}
