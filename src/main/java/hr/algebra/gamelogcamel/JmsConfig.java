package hr.algebra.gamelogcamel;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.camel.component.jms.JmsComponent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class JmsConfig {

    private final BackendConfig config;

    public JmsConfig(BackendConfig config) {
        this.config = config;
    }

    @Bean
    public ActiveMQConnectionFactory activeMQConnectionFactory() {
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory();
        factory.setBrokerURL(config.getActivemqBrokerUrl());
        factory.setUserName(config.getActivemqUsername());
        factory.setPassword(config.getActivemqPassword());
        factory.setTrustedPackages(List.of("java.lang", "java.util", "hr.algebra"));
        return factory;
    }

    @Bean
    public JmsComponent jms(ActiveMQConnectionFactory factory) {
        JmsComponent jms = new JmsComponent();
        jms.setConnectionFactory(factory);
        return jms;
    }
}