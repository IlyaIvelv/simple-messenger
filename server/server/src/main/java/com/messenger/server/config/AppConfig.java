package com.messenger.server.config;

public final class AppConfig {
    public static final int PORT = Integer.parseInt(System.getProperty("MESSENGER_PORT", "8888"));

    private AppConfig() {}
}