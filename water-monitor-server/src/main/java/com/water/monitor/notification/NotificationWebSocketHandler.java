package com.water.monitor.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private final Map<String, Set<WebSocketSession>> userSessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public NotificationWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Object usernameAttr = session.getAttributes().get("username");
        if (usernameAttr == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("missing username"));
            return;
        }
        String username = usernameAttr.toString();
        userSessions.computeIfAbsent(username, key -> new CopyOnWriteArraySet<>()).add(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Object usernameAttr = session.getAttributes().get("username");
        if (usernameAttr == null) {
            return;
        }
        String username = usernameAttr.toString();
        Set<WebSocketSession> sessions = userSessions.get(username);
        if (sessions == null) {
            return;
        }
        sessions.remove(session);
        if (sessions.isEmpty()) {
            userSessions.remove(username);
        }
    }

    public void pushUnreadCount(String username, long unreadCount) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "UNREAD_COUNT");
        payload.put("unreadCount", unreadCount);
        sendToUser(username, payload);
    }

    public void pushNewNotice(String username, Map<String, Object> notice) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "NEW_NOTICE");
        payload.put("notice", notice);
        sendToUser(username, payload);
    }

    private void sendToUser(String username, Map<String, Object> payload) {
        Set<WebSocketSession> sessions = userSessions.get(username);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        try {
            String text = objectMapper.writeValueAsString(payload);
            TextMessage message = new TextMessage(text);
            for (WebSocketSession session : sessions) {
                if (session.isOpen()) {
                    session.sendMessage(message);
                }
            }
        } catch (IOException ignored) {
            // Ignore transient websocket send failures.
        }
    }
}
