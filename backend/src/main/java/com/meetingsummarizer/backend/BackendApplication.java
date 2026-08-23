package com.meetingsummarizer.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. Running this class starts the embedded web server
 * (default port 8080) and wires up all the @Controller, @Service,
 * and @Repository classes in this package and its subpackages.
 */
@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

}
