package hr.algebra.gamelogcamel;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;

@Component
public class JwtTokenProvider {

    private final BackendConfig config;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper json = new ObjectMapper();

    private String cachedToken;
    private Instant expiresAt;

    public JwtTokenProvider(BackendConfig config) {
        this.config = config;
    }

    public synchronized String getToken() {
        if (cachedToken == null || isExpired()) {
            login();
        }
        return cachedToken;
    }

    private boolean isExpired() {
        return expiresAt == null || Instant.now().isAfter(expiresAt);
    }

    private void login() {
        try {
            String body = String.format(
                    "{\"username\":\"%s\",\"password\":\"%s\"}",
                    config.getUsername(), config.getPassword()
            );
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(config.getBaseUrl() + "/api/auth/login"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .timeout(Duration.ofSeconds(15))
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) {
                throw new IllegalStateException("Login failed: HTTP " + resp.statusCode() + " — " + resp.body());
            }
            JsonNode node = json.readTree(resp.body());
            cachedToken = node.get("accessToken").asText();

            long expiresInMs = node.has("expiresIn") ? node.get("expiresIn").asLong() : 900000;
            expiresAt = Instant.now().plusMillis(expiresInMs).minusSeconds(30);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot obtain JWT: " + e.getMessage(), e);
        }
    }
}