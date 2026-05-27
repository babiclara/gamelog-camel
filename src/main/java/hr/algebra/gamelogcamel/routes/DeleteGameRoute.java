package hr.algebra.gamelogcamel.routes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import hr.algebra.gamelogcamel.BackendConfig;
import hr.algebra.gamelogcamel.JwtTokenProvider;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class DeleteGameRoute extends RouteBuilder {

    private final BackendConfig config;
    private final JwtTokenProvider jwt;
    private final ObjectMapper mapper = new ObjectMapper();

    public DeleteGameRoute(BackendConfig config, JwtTokenProvider jwt) {
        this.config = config;
        this.jwt = jwt;
    }

    @Override
    public void configure() throws Exception {

        String baseUrl = config.getBaseUrl();

        from("timer:deleteGameTimer?period=120000&delay=45000")
                .routeId("delete-game-route")
                .log("[DELETE] Looking for a Camel-created game to delete")
                .setHeader("Authorization", () -> "Bearer " + jwt.getToken())
                .setHeader("Accept", constant("application/json"))
                .setHeader("CamelHttpMethod", constant("GET"))
                .removeHeader("CamelHttpUri")
                .to(baseUrl + "/api/games?bridgeEndpoint=true")
                .convertBodyTo(String.class)
                .process(exchange -> {
                    String listJson = exchange.getMessage().getBody(String.class);
                    JsonNode arr = mapper.readTree(listJson);
                    Long victimId = null;
                    String victimTitle = null;
                    for (JsonNode g : arr) {
                        String title = g.path("title").asText("");
                        if (title.startsWith("Camel Test Game")) {
                            victimId = g.path("id").asLong();
                            victimTitle = title;
                            break;
                        }
                    }
                    if (victimId == null) {
                        exchange.getMessage().setHeader("skipDelete", true);
                        return;
                    }
                    exchange.getMessage().setHeader("skipDelete", false);
                    exchange.getMessage().setHeader("targetUrl", baseUrl + "/api/games/" + victimId);
                    exchange.getMessage().setHeader("victimTitle", victimTitle);
                    exchange.getMessage().setBody(null);
                })
                .choice()
                .when(simple("${header.skipDelete} == true"))
                .log("[DELETE] No Camel-created games found to delete; skipping.")
                .otherwise()
                .log("[DELETE] Deleting ${header.victimTitle}")
                .setHeader("Authorization", () -> "Bearer " + jwt.getToken())
                .setHeader("CamelHttpMethod", constant("DELETE"))
                .setHeader("LogMethod", constant("DELETE"))
                .setHeader("LogUrl", simple("${header.targetUrl}"))
                .setHeader("LogRequestBody", constant(""))
                .removeHeader("CamelHttpUri")
                .toD("${header.targetUrl}?bridgeEndpoint=true")
                .convertBodyTo(String.class)
                .to("direct:writeLog")
                .end();
    }
}