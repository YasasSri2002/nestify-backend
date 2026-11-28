package edu.bootcamp_sb.service_market.websocket;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.security.Principal;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

/**
 * Intercepts the WebSocket handshake and resolves a Principal from:
 *  1. The "Authorization: Bearer <token>" HTTP header (Postman / server clients)
 *  2. An HttpOnly cookie named "access_token"             (browser clients)
 *
 * The resolved Principal is stored in WebSocket attributes so that
 * WebSocketSession.getPrincipal() is non-null inside WebSocketHandler.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    private static final String COOKIE_NAME = "access_token";

    private final JwtDecoder jwtDecoder;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
            WebSocketHandler wsHandler, Map<String, Object> attributes) {

        String rawToken = resolveToken(request);

        if (rawToken == null) {
            log.warn("WebSocket handshake rejected – no JWT found in Authorization header or '{}' cookie", COOKIE_NAME);
            return false; // reject handshake → HTTP 401
        }

        try {
            Jwt jwt = jwtDecoder.decode(rawToken);
            String subject = jwt.getSubject();
            // Store a simple Principal so session.getPrincipal().getName() == JWT sub
            attributes.put("principal", (Principal) () -> subject);
            log.info("WebSocket handshake accepted for subject: {}", subject);
            return true;
        } catch (JwtException e) {
            log.warn("WebSocket handshake rejected – invalid JWT: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
            WebSocketHandler wsHandler, Exception exception) {
        // nothing needed after handshake
    }

    // -------------------------------------------------------------------------

    private String resolveToken(ServerHttpRequest request) {
        // 1. Standard Authorization header: "Bearer <token>"
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        // 2. HttpOnly cookie (browser clients cannot set Authorization header on ws://)
        if (request instanceof ServletServerHttpRequest servletRequest) {
            HttpServletRequest httpRequest = servletRequest.getServletRequest();
            Cookie[] cookies = httpRequest.getCookies();
            if (cookies != null) {
                Optional<Cookie> tokenCookie = Arrays.stream(cookies)
                        .filter(c -> COOKIE_NAME.equals(c.getName()))
                        .findFirst();
                if (tokenCookie.isPresent()) {
                    return tokenCookie.get().getValue();
                }
            }
        }

        return null;
    }
}
