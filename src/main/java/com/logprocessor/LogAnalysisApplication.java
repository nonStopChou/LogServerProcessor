package com.logprocessor;

import org.springframework.boot.SpringApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
@RequiredArgsConstructor
@EnableScheduling
public class LogAnalysisApplication {

    public static void main(String[] args) {
        SpringApplication.run(LogAnalysisApplication.class, args);
    }


}
