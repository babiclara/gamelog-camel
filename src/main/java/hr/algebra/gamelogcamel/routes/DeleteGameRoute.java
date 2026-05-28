package hr.algebra.gamelogcamel.routes;

import hr.algebra.gamelogcamel.BackendConfig;
import hr.algebra.gamelogcamel.JwtTokenProvider;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class DeleteGameRoute extends RouteBuilder {

    private final BackendConfig config;
    private final JwtTokenProvider jwt;

    public DeleteGameRoute(BackendConfig config, JwtTokenProvider jwt) {
        this.config = config;
        this.jwt = jwt;
    }

    @Override
    public void configure() throws Exception {

        String url = config.getBaseUrl() + "/api/games/9999";

        from("timer:deleteGameTimer?period=60000&delay=30000")
                .routeId("delete-game-route")
                .log("[DELETE] Calling /api/games/9999")
                .setHeader("Authorization", () -> "Bearer " + jwt.getToken())
                .setHeader("CamelHttpMethod", constant("DELETE"))
                .setHeader("LogMethod", constant("DELETE"))
                .setHeader("LogUrl", constant(url))
                .setHeader("RouteAuthToken", constant("gamelog-internal"))
                .to(url + "?bridgeEndpoint=true&throwExceptionOnFailure=false")
                .convertBodyTo(String.class)
                .to("direct:writeLog");
    }
}