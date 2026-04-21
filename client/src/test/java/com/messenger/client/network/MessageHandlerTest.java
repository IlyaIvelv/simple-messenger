package com.messenger.client.network;

import com.messenger.shared.model.Message;
import org.junit.jupiter.api.Test;
import java.io.BufferedReader;
import java.io.StringReader;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class MessageHandlerTest {

    @Test
    void handleMessage() {
        String json = "{\"type\":\"TEXT\",\"from\":\"alice\",\"to\":\"bob\",\"content\":\"hello\",\"timestamp\":123}";
        BufferedReader reader = new BufferedReader(new StringReader(json + "\n"));
        AtomicReference<Message> captured = new AtomicReference<>();

        MessageHandler handler = new MessageHandler(reader, captured::set);
        handler.run(); // Синхронно обрабатываем

        Message msg = captured.get();
        assertNotNull(msg);
        assertEquals("alice", msg.from());
        assertEquals("hello", msg.content());
    }
}