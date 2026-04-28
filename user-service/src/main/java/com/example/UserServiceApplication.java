package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * @author juci
 */
@SpringBootApplication(scanBasePackages = {
    "com.example",
    "com.example.controller",
    "com.example.service",
    "com.example.repository",
    "com.example.entity",
    "com.example.dto",
    "com.example.exception",
    "com.example.config",
    "com.example.util"
})
@EnableJpaRepositories(basePackages = "com.example.repository")
@EntityScan(basePackages = "com.example.entity")
public class UserServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(UserServiceApplication.class, args);
  }

}
