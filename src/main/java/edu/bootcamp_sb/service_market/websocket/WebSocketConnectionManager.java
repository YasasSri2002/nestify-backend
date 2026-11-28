package edu.bootcamp_sb.service_market.websocket;

import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;

import java.util.Set;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketConnectionManager {

    private final ConcurrentHashMap<String,Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();

    public void addSession(String userId,WebSocketSession session){

        WebSocketSession safeSession = new ConcurrentWebSocketSessionDecorator(
                session, 10_000, 512 * 1024);

        sessions.computeIfAbsent(userId,key-> ConcurrentHashMap.newKeySet()).add(safeSession);
    }

    public void removeSession(String userId,WebSocketSession session){
        Set<WebSocketSession> userSessions = sessions.get(userId);
        if (userSessions != null) {
            userSessions.remove(session);

            if (userSessions.isEmpty()) {
                sessions.remove(userId, userSessions);
            }
        }
    }

    public void sendMessage(String userId, String message){
        if (userId == null) {
            return;
        }

        Set<WebSocketSession> webSocketSessions = sessions.get(userId);

        if (webSocketSessions == null || webSocketSessions.isEmpty()) {
            return;
        }

        webSocketSessions.forEach(session -> {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                } catch (IOException exception) {
                    removeSession(userId, session);
                }
            }
        });

    }

}
