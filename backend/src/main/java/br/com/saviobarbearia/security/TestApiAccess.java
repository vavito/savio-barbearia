package br.com.saviobarbearia.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class TestApiAccess {
    private final byte[] expectedKey;

    public TestApiAccess(@Value("${savio.test-api.key:}") String key) {
        expectedKey = key.isBlank() ? new byte[0] : key.getBytes(StandardCharsets.UTF_8);
    }

    public void requireKey(String suppliedKey) {
        if (expectedKey.length == 0) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        if (suppliedKey == null || !MessageDigest.isEqual(expectedKey,
                suppliedKey.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
