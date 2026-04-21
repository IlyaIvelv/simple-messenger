package com.messenger.server.network;

import com.messenger.shared.model.*;
import com.messenger.shared.util.JsonUtil;
import com.messenger.server.auth.AuthService;
import com.messenger.server.logging.LogConfig;
import com.messenger.server.routing.MessageRouter;
import org.slf4j.Logger;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private static final Logger log = LogConfig.get(ClientHandler.class);
    private final Socket socket;
    private final AuthService authService;
    private final MessageRouter router;
    private String authenticatedUser;

    public ClientHandler(Socket socket, AuthService authService, MessageRouter router) {
        this.socket = socket;
        this.authService = authService;
        this.router = router;
    }

    @Override
    public void run() {
        try (var in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             var out = new PrintWriter(socket.getOutputStream(), true)) {

            // Auth
            String line = in.readLine();
            if (line == null) return;
            AuthRequest req = JsonUtil.fromJson(line, AuthRequest.class);
            if (!authService.authenticate(req.login(), req.password())) {
                out.println(JsonUtil.toJson(new AuthResponse(false, "Invalid credentials")));
                socket.close();
                return;
            }
            authenticatedUser = req.login();
            out.println(JsonUtil.toJson(new AuthResponse(true, "OK")));
            router.register(authenticatedUser, out);
            log.info("Authenticated: {}", authenticatedUser);

            // Message loop
            while ((line = in.readLine()) != null) {
                Message msg = JsonUtil.fromJson(line, Message.class);
                if ("TEXT".equals(msg.type())) {
                    router.route(msg);
                }
            }
        } catch (IOException e) {
            log.error("Client error [{}]", authenticatedUser, e);
        } finally {
            if (authenticatedUser != null) router.unregister(authenticatedUser);
            try { socket.close(); } catch (IOException ignored) {}
        }
    }
}