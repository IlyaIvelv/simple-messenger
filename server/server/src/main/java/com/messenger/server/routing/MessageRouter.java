package com.messenger.server.routing;

import com.messenger.shared.model.Message;
import com.messenger.shared.util.JsonUtil;
import com.messenger.server.logging.LogConfig;
import org.slf4j.Logger;

import java.io.PrintWriter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MessageRouter {
    private static final Logger log = LogConfig.get(MessageRouter.class);
    private final Map<String, PrintWriter> clients = new ConcurrentHashMap<>();

    public void register(String login, PrintWriter out) {
        clients.put(login, out);
        log.info("Client registered: {}", login);
    }

    public void unregister(String login) {
        clients.remove(login);
        log.info("Client unregistered: {}", login);
    }

    public void route(Message msg) {
        log.info("Routing: {} -> {}", msg.from(), msg.to());
        PrintWriter out = clients.get(msg.to());
        if (out != null) {
            out.println(JsonUtil.toJson(msg));
            out.flush();
        } else {
            log.warn("Recipient offline: {}", msg.to());
        }
    }
}