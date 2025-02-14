package io.backend.demo.service.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class GoogleTokenVerification {

    @Value("${google.client.id}")
    private String clientId;

    public GoogleIdToken verifyToken(@Valid String idToken) throws Exception {
        if (idToken == null || idToken.isEmpty()) {
            throw new IllegalArgumentException("ID token cannot be null or empty");
        }
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                GoogleNetHttpTransport.newTrustedTransport(), GsonFactory.getDefaultInstance()).setAudience(Collections.singletonList(clientId)).build();
        return verifier.verify(idToken);
    }
}
