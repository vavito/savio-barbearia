package br.com.saviobarbearia.notifications.client;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import java.io.IOException;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FcmClient {
    private final String projectId;
    private FirebaseMessaging messaging;

    public FcmClient(@Value("${savio.firebase.project-id}") String projectId) {
        this.projectId = projectId;
    }

    public String send(String fid, Map<String, String> data)
            throws IOException, FirebaseMessagingException {
        return messaging().send(Message.builder()
                .setFid(fid)
                .putAllData(data)
                .setAndroidConfig(AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .setTtl(120_000)
                        .build())
                .build());
    }

    private synchronized FirebaseMessaging messaging() throws IOException {
        if (messaging == null) {
            var options = FirebaseOptions.builder()
                    .setProjectId(projectId)
                    .setCredentials(GoogleCredentials.getApplicationDefault())
                    .setConnectTimeout(5_000)
                    .setReadTimeout(10_000)
                    .build();
            messaging = FirebaseMessaging.getInstance(FirebaseApp.initializeApp(options));
        }
        return messaging;
    }
}
