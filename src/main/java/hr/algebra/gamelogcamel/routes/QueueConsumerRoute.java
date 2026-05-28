package hr.algebra.gamelogcamel.routes;

import hr.algebra.gamelogcamel.PayloadCrypto;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class QueueConsumerRoute extends RouteBuilder {

    private final PayloadCrypto crypto;

    public QueueConsumerRoute(PayloadCrypto crypto) {
        this.crypto = crypto;
    }

    @Override
    public void configure() throws Exception {

        from("jms:queue:gamelog.rest.calls")
                .routeId("queue-consumer-route")
                .process(exchange -> {
                    String encrypted = exchange.getMessage().getBody(String.class);
                    String decrypted = crypto.decrypt(encrypted);
                    exchange.getMessage().setBody(decrypted);
                })
                .log("[QUEUE] Received and decrypted message:\n${body}");
    }
}