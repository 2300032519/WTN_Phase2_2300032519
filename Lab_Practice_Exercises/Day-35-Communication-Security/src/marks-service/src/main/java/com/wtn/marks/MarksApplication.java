package com.wtn.marks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.cloud.openfeign.EnableFeignClients
public class MarksApplication {
    public static void main(String[] args) {
        SpringApplication.run(MarksApplication.class, args);
    }
}
