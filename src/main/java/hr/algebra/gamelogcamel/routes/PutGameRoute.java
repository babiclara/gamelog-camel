package hr.algebra.gamelogcamel.routes;

import hr.algebra.gamelogcamel.BackendConfig;
import hr.algebra.gamelogcamel.JwtTokenProvider;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class PutGameRoute extends RouteBuilder {

    private final BackendConfig config;
    private final JwtTokenProvider jwt;

    public PutGameRoute(BackendConfig config, JwtTokenProvider jwt) {
        this.config = config;
        this.jwt = jwt;
    }

    @Override
    public void configure() throws Exception {

        String url = config.getBaseUrl() + "/api/games/1";

        String requestBody = """
            {
              "title": "Elden Ring",
              "developer": "FromSoftware",
              "genre": "SOULSLIKE",
              "platform": "PS5",
              "status": "COMPLETED_100",
              "review": "Updated by Camel PUT route"
            }
            """;

        from("timer:putGameTimer?period=60000&delay=25000")
                .routeId("put-game-route")
                .log("[PUT] Updating game /api/games/1")
                .setHeader("Authorization", () -> "Bearer " + jwt.getToken())
                .setHeader("Content-Type", constant("application/json"))
                .setHeader("Accept", constant("application/json"))
                .setHeader("CamelHttpMethod", constant("PUT"))
                .setHeader("LogMethod", constant("PUT"))
                .setHeader("LogUrl", constant(url))
                .setHeader("LogRequestBody", constant(requestBody))
                .setHeader("RouteAuthToken", constant("gamelog-internal"))
                .setBody(constant(requestBody))
                .to(url + "?bridgeEndpoint=true&throwExceptionOnFailure=false")
                .convertBodyTo(String.class)
                .to("direct:writeLog");
    }
}