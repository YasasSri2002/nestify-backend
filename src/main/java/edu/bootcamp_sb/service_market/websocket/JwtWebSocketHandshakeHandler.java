package edu.bootcamp_sb.service_market.websocket;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

/**
 * Reads the Principal that JwtHandshakeInterceptor stored in the
 * WebSocket attributes map and returns it as the session Principal.
 * This is what makes session.getPrincipal() non-null in WebSocketHandler.
 */
@Component
public class JwtWebSocketHandshakeHandler extends DefaultHandshakeHandler {

    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler, Map<String, Object> attributes) {

        return (Principal) attributes.get("principal");
    }
}
