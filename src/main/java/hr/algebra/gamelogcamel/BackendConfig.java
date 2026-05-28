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

    @Value("${gamelog.activemq.broker-url}")
    private String activemqBrokerUrl;

    @Value("${gamelog.activemq.username}")
    private String activemqUsername;

    @Value("${gamelog.activemq.password}")
    private String activemqPassword;

    public String getBaseUrl() { return baseUrl; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getLogDirectory() { return logDirectory; }
    public String getActivemqBrokerUrl() { return activemqBrokerUrl; }
    public String getActivemqUsername() { return activemqUsername; }
    public String getActivemqPassword() { return activemqPassword; }
}