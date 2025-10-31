package com.example.extractionresults;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
        "com.example.app",
        "controller",
        "service",
        "repository",
        "entity",
        "dto",
        "exception",
        "config"
})
@EnableJpaRepositories(basePackages = "repository")
@EntityScan(basePackages = "entity")
public class ExtractionResultsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExtractionResultsApplication.class, args);
    }

}
