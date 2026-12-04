package com.undercontroll.infrastructure.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Configuration
public class FirebaseConfig {

    private final String firebaseConfigPath;
    private final ResourceLoader resourceLoader;

    public FirebaseConfig(@Value("${firebase.config.path:classpath:firebase-service-account.json}") String firebaseConfigPath,
                          ResourceLoader resourceLoader) {
        this.firebaseConfigPath = firebaseConfigPath;
        this.resourceLoader = resourceLoader;
    }

    @Bean
    public FirebaseApp initializeFirebase() throws IOException {
        if (FirebaseApp.getApps().isEmpty()) {
            try {
                InputStream serviceAccount = resourceLoader.getResource(firebaseConfigPath).getInputStream();

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();

                FirebaseApp app = FirebaseApp.initializeApp(options);
                log.info("Firebase Admin SDK initialized successfully");
                return app;
            } catch (IOException e) {
                log.error("Failed to initialize Firebase Admin SDK", e);
                throw e;
            }
        }
        return FirebaseApp.getInstance();
    }
}

