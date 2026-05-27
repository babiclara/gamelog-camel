package hr.algebra.gamelogcamel.routes;

import hr.algebra.gamelogcamel.BackendConfig;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class FileLoggingRoute extends RouteBuilder {

    private final BackendConfig config;

    public FileLoggingRoute(BackendConfig config) {
        this.config = config;
    }

    @Override
    public void configure() throws Exception {

        from("direct:writeLog")
                .routeId("file-logging-route")
                .process(exchange -> {
                    String method = exchange.getMessage().getHeader("LogMethod", String.class);
                    String url = exchange.getMessage().getHeader("LogUrl", String.class);
                    String requestBody = exchange.getMessage().getHeader("LogRequestBody", String.class);
                    Integer status = exchange.getMessage().getHeader(
                            "CamelHttpResponseCode", Integer.class);
                    String responseBody = exchange.getMessage().getBody(String.class);
                    String timestamp = LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                    StringBuilder entry = new StringBuilder();
                    entry.append("===========================================\n");
                    entry.append("Timestamp: ").append(timestamp).append("\n");
                    entry.append("Request:   ").append(method).append(" ").append(url).append("\n");
                    if (requestBody != null && !requestBody.isBlank()) {
                        entry.append("Request body:\n").append(requestBody).append("\n");
                    }
                    entry.append("Response:  HTTP ").append(status).append("\n");
                    entry.append("Response body:\n");
                    entry.append(responseBody == null || responseBody.isBlank() ? "(empty)" : responseBody)
                            .append("\n");
                    entry.append("===========================================\n\n");

                    exchange.getMessage().setBody(entry.toString());

                    String filename = method.toLowerCase() + "-"
                            + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"))
                            + ".txt";
                    exchange.getMessage().setHeader("CamelFileName", filename);
                })
                .to("file:" + config.getLogDirectory() + "?fileExist=Append")
                .log("[${header.LogMethod}] Saved to ${header.CamelFileName}");
    }
}