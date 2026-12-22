package com.duckstore;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class DuckStoreBackendApplication {
public static void main(String[] args) {
    SpringApplication.run(DuckStoreBackendApplication.class, args);
        log.info("DuckStoreBackendApplication started successfully");
    }
}