package com.pharmacy.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Slf4j
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Configure the message broker to enable a simple memory-based message broker
     * to carry the subscriptions and relay the messages to the subscribed users.
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        log.info("Configuring WebSocket message broker");
        
        // Enable a simple in-memory message broker
        config.enableSimpleBroker("/topic", "/queue");
        
        // Set the prefix for the methods that send messages
        config.setApplicationDestinationPrefixes("/app");
        
        // Set heartbeat for user queues
        config.setUserDestinationPrefix("/user");
        
        log.debug("Message broker configured with topics: /topic, /queue");
    }

    /**
     * Configure the WebSocket transport layer.
     * Register the STOMP endpoint for WebSocket connections.
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        log.info("Registering STOMP endpoints");
        
        registry.addEndpoint("/ws")
                .setAllowedOrigins("http://localhost:3000", "http://localhost:3003", "http://localhost:5173")
                .withSockJS()
                .setHeartbeatTime(25000);
        
        registry.addEndpoint("/ws")
                .setAllowedOrigins("http://localhost:3000", "http://localhost:3003", "http://localhost:5173");
        
        log.debug("STOMP endpoint /ws registered with allowed origins");
    }
}
