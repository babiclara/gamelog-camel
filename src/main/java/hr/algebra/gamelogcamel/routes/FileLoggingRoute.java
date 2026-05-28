package hr.algebra.gamelogcamel.routes;

import hr.algebra.gamelogcamel.BackendConfig;
import hr.algebra.gamelogcamel.PayloadCrypto;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class FileLoggingRoute extends RouteBuilder {

    private final BackendConfig config;
    private final PayloadCrypto crypto;

    public FileLoggingRoute(BackendConfig config, PayloadCrypto crypto) {
        this.config = config;
        this.crypto = crypto;
    }

    @Override
    public void configure() throws Exception {

        from("direct:writeLog")
                .routeId("file-logging-route")
                .routePolicyRef("authorizationRoutePolicy")
                .process(exchange -> {
                    String method = exchange.getMessage().getHeader("LogMethod", String.class);
                    String url = exchange.getMessage().getHeader("LogUrl", String.class);
                    String requestBody = exchange.getMessage().getHeader("LogRequestBody", String.class);
                    Integer status = exchange.getMessage().getHeader("CamelHttpResponseCode", Integer.class);
                    String responseBody = exchange.getMessage().getBody(String.class);
                    String timestamp = LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                    String text = "Timestamp: " + timestamp + "\n"
                            + "Request: " + method + " " + url + "\n"
                            + "Request body: " + (requestBody == null ? "(none)" : requestBody) + "\n"
                            + "Response status: " + status + "\n"
                            + "Response body: " + (responseBody == null || responseBody.isBlank() ? "(empty)" : responseBody) + "\n";

                    exchange.getMessage().setBody(text);

                    String filename = method.toLowerCase() + "-"
                            + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"))
                            + ".txt";
                    exchange.getMessage().setHeader("CamelFileName", filename);
                })
                .to("file:" + config.getLogDirectory())
                .process(exchange -> {
                    String plain = exchange.getMessage().getBody(String.class);
                    String encrypted = crypto.encrypt(plain);
                    exchange.getMessage().setBody(encrypted);
                })
                .to("jms:queue:gamelog.rest.calls")
                .log("[${header.LogMethod}] Saved to file (plain) and queue (encrypted)");
    }
}