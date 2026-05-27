package hr.algebra.gamelogcamel;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BackendConfig {

    @Value("${gamelog.backend.base-url}")
    private String baseUrl;

    @Value("${gamelog.backend.username}")
    private String username;

    @Value("${gamelog.backend.password}")
    private String password;

    @Value("${gamelog.log.directory}")
    private String logDirectory;

    public String getBaseUrl() { return baseUrl; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getLogDirectory() { return logDirectory; }
}