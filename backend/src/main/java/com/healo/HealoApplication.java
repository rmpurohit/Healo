package com.healo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HealoApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealoApplication.class, args);
    }
}
