package hr.algebra.gamelogcamel;

import org.apache.camel.Exchange;
import org.apache.camel.Route;
import org.apache.camel.spi.RoutePolicy;
import org.apache.camel.support.RoutePolicySupport;
import org.springframework.stereotype.Component;

@Component
public class AuthorizationRoutePolicy extends RoutePolicySupport implements RoutePolicy {

    private static final String AUTH_HEADER = "RouteAuthToken";
    private static final String EXPECTED_VALUE = "gamelog-internal";

    @Override
    public void onExchangeBegin(Route route, Exchange exchange) {
        String token = exchange.getMessage().getHeader(AUTH_HEADER, String.class);

        if (token == null || !token.equals(EXPECTED_VALUE)) {
            exchange.setRouteStop(true);
            throw new SecurityException(
                    "Unauthorized access to route '" + route.getId()
                            + "': missing or invalid " + AUTH_HEADER);
        }
    }
}