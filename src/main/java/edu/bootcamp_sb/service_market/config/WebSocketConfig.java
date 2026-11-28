package edu.bootcamp_sb.service_market.config;

import edu.bootcamp_sb.service_market.websocket.JwtHandshakeInterceptor;
import edu.bootcamp_sb.service_market.websocket.JwtWebSocketHandshakeHandler;
import edu.bootcamp_sb.service_market.websocket.WebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final WebSocketHandler webSocketHandler;
    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;
    private final JwtWebSocketHandshakeHandler jwtWebSocketHandshakeHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {

        registry.addHandler(webSocketHandler, "/ws")
                .addInterceptors(jwtHandshakeInterceptor)
                .setHandshakeHandler(jwtWebSocketHandshakeHandler)
                .setAllowedOriginPatterns("*");

    }
}