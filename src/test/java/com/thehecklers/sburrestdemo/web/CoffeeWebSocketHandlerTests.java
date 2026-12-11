package com.thehecklers.sburrestdemo.web;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class CoffeeWebSocketHandlerTests {

    private final CoffeeWebSocketHandler handler = new CoffeeWebSocketHandler(new JsonMapper());

    @Test
    void broadcastSendsCoffeeJsonToEveryOpenSession() throws Exception {
        WebSocketSession first = openSession("first");
        WebSocketSession second = openSession("second");
        handler.afterConnectionEstablished(first);
        handler.afterConnectionEstablished(second);

        handler.broadcastCoffees(List.of(new CoffeeMessage("id-1", "Kaffa")));

        verify(first).sendMessage(any(TextMessage.class));
        verify(second).sendMessage(any(TextMessage.class));
    }

    @Test
    void broadcastSkipsSessionsThatAreNoLongerOpen() throws Exception {
        WebSocketSession session = openSession("closed");
        handler.afterConnectionEstablished(session);
        given(session.isOpen()).willReturn(false);

        handler.broadcastCoffees(List.of(new CoffeeMessage("id-1", "Kaffa")));

        verify(session, never()).sendMessage(any(TextMessage.class));
    }

    @Test
    void connectionCloseRemovesSessionFromBroadcast() throws Exception {
        WebSocketSession session = openSession("leaving");
        handler.afterConnectionEstablished(session);
        handler.afterConnectionClosed(session, CloseStatus.NORMAL);

        handler.broadcastCoffees(List.of(new CoffeeMessage("id-1", "Kaffa")));

        verify(session, never()).sendMessage(any(TextMessage.class));
    }

    @Test
    void sendFailureDoesNotBreakBroadcastForRemainingSessions() throws Exception {
        WebSocketSession failing = openSession("failing");
        WebSocketSession healthy = openSession("healthy");
        handler.afterConnectionEstablished(failing);
        handler.afterConnectionEstablished(healthy);
        doThrow(new IOException("broken pipe"))
                .when(failing).sendMessage(any(TextMessage.class));

        handler.broadcastCoffees(List.of(new CoffeeMessage("id-1", "Kaffa")));

        verify(healthy).sendMessage(any(TextMessage.class));
    }

    @Test
    void incomingMessageIsRelayedOnlyToOtherClients() throws Exception {
        WebSocketSession sender = openSession("sender");
        WebSocketSession receiver = openSession("receiver");
        handler.afterConnectionEstablished(sender);
        handler.afterConnectionEstablished(receiver);
        TextMessage message = new TextMessage("hello");

        handler.handleTextMessage(sender, message);

        verify(receiver).sendMessage(message);
        verify(sender, never()).sendMessage(any(TextMessage.class));
    }

    @Test
    void coffeePayloadIsJsonArrayWithIdAndName() throws Exception {
        WebSocketSession session = openSession("json");
        handler.afterConnectionEstablished(session);

        handler.broadcastCoffees(List.of(new CoffeeMessage("id-1", "Kaffa")));

        assertThat(sentPayload(session))
                .contains("\"id\":\"id-1\"")
                .contains("\"name\":\"Kaffa\"");
    }

    private WebSocketSession openSession(String id) {
        WebSocketSession session = mock(WebSocketSession.class);
        given(session.getId()).willReturn(id);
        given(session.isOpen()).willReturn(true);
        return session;
    }

    private String sentPayload(WebSocketSession session) throws Exception {
        ArgumentCaptor<TextMessage> captor = ArgumentCaptor.forClass(TextMessage.class);
        verify(session).sendMessage(captor.capture());
        return captor.getValue().getPayload();
    }
}
