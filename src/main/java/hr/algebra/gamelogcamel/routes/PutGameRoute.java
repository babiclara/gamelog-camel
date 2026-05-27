package hr.algebra.gamelogcamel.routes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import hr.algebra.gamelogcamel.BackendConfig;
import hr.algebra.gamelogcamel.JwtTokenProvider;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class PutGameRoute extends RouteBuilder {

    private final BackendConfig config;
    private final JwtTokenProvider jwt;
    private final ObjectMapper mapper = new ObjectMapper();

    public PutGameRoute(BackendConfig config, JwtTokenProvider jwt) {
        this.config = config;
        this.jwt = jwt;
    }

    @Override
    public void configure() throws Exception {

        String baseUrl = config.getBaseUrl();

        from("timer:putGameTimer?period=60000&delay=25000")
                .routeId("put-game-route")
                .log("[PUT] Looking up a game to update")
                .setHeader("Authorization", () -> "Bearer " + jwt.getToken())
                .setHeader("Accept", constant("application/json"))
                .setHeader("CamelHttpMethod", constant("GET"))
                .removeHeader("CamelHttpUri")
                .to(baseUrl + "/api/games?bridgeEndpoint=true")
                .convertBodyTo(String.class)
                .process(exchange -> {
                    String listJson = exchange.getMessage().getBody(String.class);
                    JsonNode arr = mapper.readTree(listJson);
                    if (arr.isEmpty()) {
                        throw new IllegalStateException("No games on backend to update");
                    }
                    JsonNode first = arr.get(0);
                    long id = first.get("id").asLong();

                    String newReview = "Updated by Camel PUT route at "
                            + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                    ((com.fasterxml.jackson.databind.node.ObjectNode) first).put("review", newReview);

                    String updatedJson = mapper.writeValueAsString(first);
                    exchange.getMessage().setBody(updatedJson);
                    exchange.getMessage().setHeader("LogRequestBody", updatedJson);
                    exchange.getMessage().setHeader("targetUrl", baseUrl + "/api/games/" + id);
                })
                .setHeader("Authorization", () -> "Bearer " + jwt.getToken())
                .setHeader("Content-Type", constant("application/json"))
                .setHeader("Accept", constant("application/json"))
                .setHeader("CamelHttpMethod", constant("PUT"))
                .setHeader("LogMethod", constant("PUT"))
                .setHeader("LogUrl", simple("${header.targetUrl}"))
                .removeHeader("CamelHttpUri")
                .toD("${header.targetUrl}?bridgeEndpoint=true")
                .convertBodyTo(String.class)
                .to("direct:writeLog");
    }
}