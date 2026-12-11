package com.thehecklers.sburrestdemo.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket-лента из главы 7.
 *
 * Держит открытые сессии и рассылает им текущий список кофе в JSON.
 * Входящие текстовые сообщения, как и в книге, пересылаются остальным
 * клиентам: это позволяет проверить канал любым WebSocket-клиентом.
 *
 * Сессии хранятся в ConcurrentWebSocketSessionDecorator: рассылка идёт из
 * потока планировщика сообщений, а пересылка входящих — из потока контейнера,
 * и отправка в один сокет из двух потоков без декоратора была бы гонкой.
 */
@Component
public class CoffeeWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(CoffeeWebSocketHandler.class);

    private static final int SEND_TIME_LIMIT_MS = 5_000;
    private static final int BUFFER_SIZE_LIMIT = 64 * 1024;

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final JsonMapper jsonMapper;

    public CoffeeWebSocketHandler(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.put(session.getId(), new ConcurrentWebSocketSessionDecorator(
                session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT));
        log.info("WebSocket connected: {} ({} sessions)", session.getId(), sessions.size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session.getId());
        log.info("WebSocket closed: {} ({} sessions)", session.getId(), sessions.size());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        sessions.forEach((id, other) -> {
            if (!id.equals(session.getId())) {
                send(other, message);
            }
        });
    }

    /**
     * Отправляет всем открытым клиентам список кофе в том виде, в котором его
     * принимает wscoffees.html: JSON-массив с id и name.
     */
    public void broadcastCoffees(List<CoffeeMessage> coffees) {
        String payload = jsonMapper.writeValueAsString(coffees);
        TextMessage message = new TextMessage(payload);
        sessions.values().forEach(session -> send(session, message));
    }

    private void send(WebSocketSession session, TextMessage message) {
        if (!session.isOpen()) {
            sessions.remove(session.getId());
            return;
        }
        try {
            session.sendMessage(message);
        } catch (IOException | RuntimeException e) {
            // Оборванное соединение не должно ломать рассылку остальным клиентам.
            sessions.remove(session.getId());
            log.warn("WebSocket send failed for {}: {}", session.getId(), e.getMessage());
        }
    }
}
