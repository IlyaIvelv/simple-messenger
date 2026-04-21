package com.messenger.shared.model;

public record Message(String type, String from, String to, String content, long timestamp) {
    public static Message text(String from, String to, String content) {
        return new Message("TEXT", from, to, content, System.currentTimeMillis());
    }
}