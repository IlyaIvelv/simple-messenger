package com.messenger.shared.util;

import com.messenger.shared.model.Message;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JsonUtilTest {

    @Test
    void testMessageSerialization() {
        Message original = Message.text("alice", "bob", "Hello");
        String json = JsonUtil.toJson(original);
        Message deserialized = JsonUtil.fromJson(json, Message.class);

        assertEquals("TEXT", deserialized.type());
        assertEquals("alice", deserialized.from());
        assertEquals("bob", deserialized.to());
        assertEquals("Hello", deserialized.content());
    }
}