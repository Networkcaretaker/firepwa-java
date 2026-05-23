package com.example.firebase.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;

// @Configuration marks this as a Spring config class — Spring creates it as a singleton on startup.
// Equivalent to a module you'd import and call once in your Node/Python app setup.
@Configuration
public class FirebaseConfig {

    // @Value injects values from application.properties
    // Like process.env.FIREBASE_PROJECT_ID in Node.js
    @Value("${firebase.service-account-path}")
    private String serviceAccountPath;

    @Value("${firebase.project-id}")
    private String projectId;

    // @PostConstruct runs this method once after the bean is created.
    // It's the right place to do one-time initialization.
    @PostConstruct
    public void initializeFirebase() throws IOException {
        // Only initialize if Firebase hasn't been set up yet
        if (FirebaseApp.getApps().isEmpty()) {
            // Load service account JSON from src/main/resources/
            InputStream serviceAccount =
                new ClassPathResource(serviceAccountPath).getInputStream();

            FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .setProjectId(projectId)
                .build();

            FirebaseApp.initializeApp(options);
            System.out.println("Firebase initialized successfully for project: " + projectId);
        }
    }
}
