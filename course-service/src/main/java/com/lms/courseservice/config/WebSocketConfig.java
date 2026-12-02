package com.lms.courseservice.config;

import com.lms.courseservice.security.DiscussionSubscriptionInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket and STOMP message broker configuration for Course Classroom Discussions.
 * Endpoints:
 * - /ws/discussions (Raw WebSocket)
 * - /ws/discussions/websocket (SockJS fallback)
 */
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final DiscussionSubscriptionInterceptor subscriptionInterceptor;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // In-memory STOMP broker routing to /topic and /queue prefixes
        registry.enableSimpleBroker("/topic", "/queue");
        // Prefix for messages bound for @MessageMapping methods
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Register raw STOMP WebSocket endpoint with wildcard CORS for microservice gateway proxy
        registry.addEndpoint("/ws/discussions")
                .setAllowedOriginPatterns("*");

        // Also enable SockJS fallback option
        registry.addEndpoint("/ws/discussions")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        // Security interceptor for CONNECT authentication and SUBSCRIBE enrollment authorization
        registration.interceptors(subscriptionInterceptor);
    }
}

