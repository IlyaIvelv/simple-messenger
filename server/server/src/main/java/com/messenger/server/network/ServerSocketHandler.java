package com.messenger.server.network;

import com.messenger.server.auth.*;
import com.messenger.server.config.AppConfig;
import com.messenger.server.logging.LogConfig;
import com.messenger.server.routing.MessageRouter;
import org.slf4j.Logger;

import java.io.IOException;import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerSocketHandler {
    private static final Logger log = LogConfig.get(ServerSocketHandler.class);

    public void start() {
        AuthService authService = new AuthService(new UserRepository());
        MessageRouter router = new MessageRouter();
        ExecutorService pool = Executors.newCachedThreadPool();

        try (ServerSocket server = new ServerSocket(AppConfig.PORT)) {
            log.info("Server started on port {}", AppConfig.PORT);
            while (true) {
                Socket client = server.accept();
                pool.execute(new ClientHandler(client, authService, router));
            }
        } catch (IOException e) {
            log.error("Server error", e);
        }
    }
}