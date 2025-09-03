package com.proiect.camin_backend.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

@Configuration
@Slf4j
public class FirebaseConfig {

    @Bean
    @ConditionalOnProperty(name = "app.firebase.enabled", havingValue = "true", matchIfMissing = false)
    public FirebaseApp firebaseApp() throws IOException {
        try {
            // Try to load from classpath
            ClassPathResource resource = new ClassPathResource("firebase-service-account.json");
            GoogleCredentials credentials = GoogleCredentials.fromStream(resource.getInputStream());
            
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .build();
                    
            FirebaseApp app = FirebaseApp.initializeApp(options);
            log.info("Firebase app initialized successfully");
            return app;
        } catch (IOException e) {
            log.warn("Firebase service account not found, trying default credentials");
            try {
                GoogleCredentials credentials = GoogleCredentials.getApplicationDefault();
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(credentials)
                        .build();
                return FirebaseApp.initializeApp(options);
            } catch (IOException ex) {
                log.error("Failed to initialize Firebase: {}", ex.getMessage());
                throw ex;
            }
        }
    }

    @Bean
    @ConditionalOnProperty(name = "app.firebase.enabled", havingValue = "true", matchIfMissing = false)
    public FirebaseMessaging firebaseMessaging(FirebaseApp firebaseApp) {
        return FirebaseMessaging.getInstance(firebaseApp);
    }
    

}
