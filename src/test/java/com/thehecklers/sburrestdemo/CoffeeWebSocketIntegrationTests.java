package com.thehecklers.sburrestdemo;

import com.thehecklers.sburrestdemo.web.CoffeeMessage;
import com.thehecklers.sburrestdemo.web.CoffeeWebSocketHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет реальную регистрацию /ws и доставку рассылки клиенту.
 * Обмен сообщениями выключен, поэтому брокер не нужен: broadcast вызывается
 * напрямую, как это сделал бы consumer из CoffeeMessagingConfig.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CoffeeWebSocketIntegrationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private CoffeeWebSocketHandler handler;

    @Test
    void connectedClientReceivesCoffeeBroadcast() throws Exception {
        BlockingQueue<String> received = new LinkedBlockingQueue<>();
        StandardWebSocketClient client = new StandardWebSocketClient();

        WebSocketSession session = client.execute(new TextWebSocketHandler() {
                    @Override
                    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
                        received.add(message.getPayload());
                    }
                }, "ws://localhost:" + port + "/ws")
                .get(5, TimeUnit.SECONDS);

        try {
            handler.broadcastCoffees(List.of(new CoffeeMessage("id-1", "Kaffa")));

            assertThat(received.poll(5, TimeUnit.SECONDS))
                    .contains("\"id\":\"id-1\"")
                    .contains("\"name\":\"Kaffa\"");
        } finally {
            session.close();
        }
    }
}
