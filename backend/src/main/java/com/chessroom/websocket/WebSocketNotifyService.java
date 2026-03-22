package com.chessroom.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebSocketNotifyService {

    private static final Logger log = LoggerFactory.getLogger(WebSocketNotifyService.class);

    @Autowired
    private NotifyWebSocketHandler handler;

    @Autowired
    private ObjectMapper objectMapper;

    public void notifyRoomStatusChange(Long roomId) {
        sendNotification("ROOM_STATUS_CHANGE", roomId);
    }

    public void notifyOrderUpdate(Long roomId) {
        sendNotification("ORDER_UPDATE", roomId);
    }

    public void notifyReservationUpdate(Long roomId) {
        sendNotification("RESERVATION_UPDATE", roomId);
    }

    private void sendNotification(String type, Long roomId) {
        try {
            Map<String, Object> msg = new HashMap<>();
            msg.put("type", type);
            msg.put("roomId", roomId);
            msg.put("timestamp", System.currentTimeMillis());
            String json = objectMapper.writeValueAsString(msg);
            handler.broadcast(json);
            log.info("WebSocket broadcast: {}", json);
        } catch (Exception e) {
            log.error("Failed to broadcast WebSocket notification", e);
        }
    }
}
