package com.mentornet.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/** Relays WebRTC signals and delivers call invitations to signed-in users. */
@Component
public class CallSignalingHandler extends TextWebSocketHandler {
    private final ObjectMapper json = new ObjectMapper();
    private final ConcurrentHashMap<String, Set<WebSocketSession>> rooms = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, WebSocketSession> onlineUsers = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, ConcurrentLinkedQueue<String>> pendingInvites = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String room = roomFrom(session);
        Long userId = userIdFrom(session);
        if (room.isBlank() && userId == null) {
            close(session, CloseStatus.BAD_DATA);
            return;
        }

        if (userId != null) {
            session.getAttributes().put("userId", userId);
            onlineUsers.put(userId, session);
            deliverQueuedInvites(userId, session);
        }

        if (!room.isBlank()) {
            session.getAttributes().put("room", room);
            Set<WebSocketSession> participants = rooms.computeIfAbsent(room, key -> ConcurrentHashMap.newKeySet());
            participants.add(session);
            notifyRoomParticipants(session, participants);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession sender, TextMessage message) {
        try {
            JsonNode payload = json.readTree(message.getPayload());
            String type = payload.path("type").asText();
            if ("invite".equals(type) || "decline".equals(type)) {
                routePrivateMessage(sender, payload, message, type);
                return;
            }
        } catch (Exception ignored) {
            // Messages that are not invitation JSON are still relayed as call-room signals.
        }

        Object roomValue = sender.getAttributes().get("room");
        if (roomValue == null) return;
        Set<WebSocketSession> participants = rooms.get(roomValue.toString());
        if (participants == null) return;
        for (WebSocketSession participant : participants) {
            if (participant != sender && participant.isOpen()) send(participant, message);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        remove(session);
    }

    private void routePrivateMessage(WebSocketSession sender, JsonNode payload, TextMessage message, String type) {
        long recipientId = payload.path("toUserId").asLong(-1);
        if (recipientId < 1) return;
        WebSocketSession recipient = onlineUsers.get(recipientId);
        boolean delivered = recipient != null && recipient.isOpen() && send(recipient, message);

        if ("invite".equals(type) && !delivered) {
            ConcurrentLinkedQueue<String> queue = pendingInvites.computeIfAbsent(recipientId, key -> new ConcurrentLinkedQueue<>());
            if (queue.size() < 5) queue.offer(message.getPayload());
        }

        String status = "{\"type\":\"invite-status\",\"room\":\"" + escape(payload.path("room").asText())
                + "\",\"status\":\"" + (delivered ? "sent" : "queued") + "\"}";
        send(sender, new TextMessage(status));
    }

    private void deliverQueuedInvites(long userId, WebSocketSession session) {
        ConcurrentLinkedQueue<String> queue = pendingInvites.remove(userId);
        if (queue == null) return;
        String invite;
        while ((invite = queue.poll()) != null) {
            if (!send(session, new TextMessage(invite))) {
                pendingInvites.computeIfAbsent(userId, key -> new ConcurrentLinkedQueue<>()).offer(invite);
                return;
            }
        }
    }

    private void notifyRoomParticipants(WebSocketSession joining, Set<WebSocketSession> participants) {
        TextMessage hello = new TextMessage("{\"type\":\"hello\"}");
        for (WebSocketSession participant : participants) {
            if (participant == joining || !participant.isOpen()) continue;
            send(participant, hello);
            send(joining, hello);
        }
    }

    private boolean send(WebSocketSession session, TextMessage message) {
        if (session == null || !session.isOpen()) return false;
        try {
            synchronized (session) { session.sendMessage(message); }
            return true;
        } catch (Exception ignored) {
            remove(session);
            return false;
        }
    }

    private void remove(WebSocketSession session) {
        Object roomValue = session.getAttributes().get("room");
        if (roomValue != null) {
            rooms.computeIfPresent(roomValue.toString(), (room, participants) -> {
                participants.remove(session);
                return participants.isEmpty() ? null : participants;
            });
        }
        Object userValue = session.getAttributes().get("userId");
        if (userValue instanceof Long userId) onlineUsers.remove(userId, session);
    }

    private String roomFrom(WebSocketSession session) { return queryValue(session, "room"); }

    private Long userIdFrom(WebSocketSession session) {
        String value = queryValue(session, "userId");
        try { return value.isBlank() ? null : Long.parseLong(value); }
        catch (NumberFormatException ignored) { return null; }
    }

    private String queryValue(WebSocketSession session, String name) {
        if (session.getUri() == null || session.getUri().getQuery() == null) return "";
        for (String pair : session.getUri().getQuery().split("&")) {
            String[] part = pair.split("=", 2);
            if (part.length == 2 && part[0].equals(name)) return URLDecoder.decode(part[1], StandardCharsets.UTF_8);
        }
        return "";
    }

    private String escape(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }

    private void close(WebSocketSession session, CloseStatus status) {
        try { session.close(status); } catch (Exception ignored) { }
    }
}
