package com.aa2.cv_management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CvManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(CvManagementApplication.class, args);
    }
}
