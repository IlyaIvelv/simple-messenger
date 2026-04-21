package com.messenger.server.routing;

import com.messenger.shared.model.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.PrintWriter;
import java.io.StringWriter;
import static org.junit.jupiter.api.Assertions.*;

class MessageRouterTest {
    private MessageRouter router;

    @BeforeEach
    void setUp() {
        router = new MessageRouter();
    }

    @Test
    void testRouteToRegisteredClient() {
        StringWriter sw = new StringWriter();
        PrintWriter writer = new PrintWriter(sw);
        router.register("bob", writer);

        Message msg = Message.text("alice", "bob", "Hi Bob!");
        router.route(msg);

        String output = sw.toString();
        assertTrue(output.contains("\"from\":\"alice\""));
        assertTrue(output.contains("\"to\":\"bob\""));
        assertTrue(output.contains("\"content\":\"Hi Bob!\""));
    }

    @Test
    void testRouteToUnregisteredClient() {
        Message msg = Message.text("alice", "unknown", "Hi?");
        // Не должно быть исключений
        assertDoesNotThrow(() -> router.route(msg));
    }

    @Test
    void testUnregister() {
        StringWriter sw = new StringWriter();
        PrintWriter writer = new PrintWriter(sw);
        router.register("bob", writer);
        router.unregister("bob");

        Message msg = Message.text("alice", "bob", "Hi again");
        router.route(msg); // Не должно писать в writer

        String output = sw.toString();
        assertTrue(output.isEmpty());
    }
}