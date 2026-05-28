package hr.algebra.gamelogcamel.routes;

import hr.algebra.gamelogcamel.BackendConfig;
import hr.algebra.gamelogcamel.JwtTokenProvider;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class PostGameRoute extends RouteBuilder {

    private final BackendConfig config;
    private final JwtTokenProvider jwt;

    public PostGameRoute(BackendConfig config, JwtTokenProvider jwt) {
        this.config = config;
        this.jwt = jwt;
    }

    @Override
    public void configure() throws Exception {

        String url = config.getBaseUrl() + "/api/games";

        from("timer:postGameTimer?period=60000&delay=10000")
                .routeId("post-game-route")
                .log("[POST] Creating new game via /api/games")
                .process(exchange -> {
                    String uniqueTitle = "Camel Test Game " + LocalDateTime.now()
                            .format(java.time.format.DateTimeFormatter.ofPattern("HHmmss"));
                    String json = """
                    {
                      "title": "%s",
                      "developer": "Camel Routes Inc.",
                      "publisher": "Apache",
                      "releaseYear": 2026,
                      "genre": "INDIE",
                      "platform": "PC_STEAM",
                      "status": "BACKLOG",
                      "platinumTrophy": false,
                      "gotyContender": false,
                      "comfortGame": false,
                      "recommendToFriend": false
                    }
                    """.formatted(uniqueTitle);
                    exchange.getMessage().setBody(json);
                    exchange.getMessage().setHeader("LogRequestBody", json);
                })
                .setHeader("Authorization", () -> "Bearer " + jwt.getToken())
                .setHeader("Content-Type", constant("application/json"))
                .setHeader("Accept", constant("application/json"))
                .setHeader("CamelHttpMethod", constant("POST"))
                .setHeader("LogMethod", constant("POST"))
                .setHeader("LogUrl", constant(url))
                .setHeader("RouteAuthToken", constant("gamelog-internal"))
                .to(url + "?bridgeEndpoint=true")
                .convertBodyTo(String.class)
                .to("direct:writeLog");
    }
}