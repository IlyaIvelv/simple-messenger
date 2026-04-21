
package com.messenger.client.config;

public final class AppConfig {
    public static final String SERVER_HOST = "localhost";
    public static final int SERVER_PORT = Integer.parseInt(System.getProperty("MESSENGER_PORT", "8888"));

    private AppConfig() {}
}