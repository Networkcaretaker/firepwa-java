package com.example.firebase;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication = @Configuration + @ComponentScan + @EnableAutoConfiguration
// It tells Spring to scan this package and wire everything together automatically.
// Think of it like the top-level app.js or main.py of your server.
@SpringBootApplication
public class FirebaseBackendApplication {

    public static void main(String[] args) {
        // Boots the embedded Tomcat server and starts the app
        SpringApplication.run(FirebaseBackendApplication.class, args);
    }
}
