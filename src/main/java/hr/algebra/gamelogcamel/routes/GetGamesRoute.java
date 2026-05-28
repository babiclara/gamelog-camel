package hr.algebra.gamelogcamel.routes;

import hr.algebra.gamelogcamel.BackendConfig;
import hr.algebra.gamelogcamel.JwtTokenProvider;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class GetGamesRoute extends RouteBuilder {

    private final BackendConfig config;
    private final JwtTokenProvider jwt;

    public GetGamesRoute(BackendConfig config, JwtTokenProvider jwt) {
        this.config = config;
        this.jwt = jwt;
    }

    @Override
    public void configure() throws Exception {

        String url = config.getBaseUrl() + "/api/games";

        from("timer:getGamesTimer?period=30000&delay=2000")
                .routeId("get-games-route")
                .log("[GET] Triggering call to /api/games")
                .setHeader("Authorization", () -> "Bearer " + jwt.getToken())
                .setHeader("Accept", constant("application/json"))
                .setHeader("CamelHttpMethod", constant("GET"))
                .setHeader("LogMethod", constant("GET"))
                .setHeader("LogUrl", constant(url))
                .setHeader("RouteAuthToken", constant("gamelog-internal"))
                .to(url + "?bridgeEndpoint=true")
                .convertBodyTo(String.class)
                .to("direct:writeLog");
    }
}