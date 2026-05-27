package hr.algebra.gamelogcamel;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class JwtTokenProvider {

    private final BackendConfig config;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper json = new ObjectMapper();

    private String cachedToken;

    public JwtTokenProvider(BackendConfig config) {
        this.config = config;
    }

    public synchronized String getToken() {
        if (cachedToken == null) {
            cachedToken = login();
        }
        return cachedToken;
    }

    public synchronized String refresh() {
        cachedToken = login();
        return cachedToken;
    }

    private String login() {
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
            return node.get("accessToken").asText();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot obtain JWT: " + e.getMessage(), e);
        }
    }
}