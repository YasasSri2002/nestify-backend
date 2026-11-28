package edu.bootcamp_sb.service_market.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.security.Principal;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketHandler extends TextWebSocketHandler {

    private final WebSocketConnectionManager webSocketConnectionManager;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {

        Principal principal = session.getPrincipal();

        if(principal == null){
            try{
                session.close(CloseStatus.NOT_ACCEPTABLE);
            }catch (IOException exception){
                log.debug(exception.getMessage());
            }
            return;
        }

        String userId = principal.getName();

        webSocketConnectionManager.addSession(userId,session);


        log.info("Client connected: {}", session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {

        String receivedMessage = message.getPayload();

        log.info("Received: {}", receivedMessage);

        session.sendMessage(
                new TextMessage("Server received: " + receivedMessage)
        );
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {

        Principal principal = session.getPrincipal();

        if (principal != null)
            webSocketConnectionManager.removeSession(principal.getName(), session);


        log.info("Client disconnected: {}", session.getId());
    }
}
