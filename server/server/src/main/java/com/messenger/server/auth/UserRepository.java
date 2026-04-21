package com.messenger.server.auth;

import org.mindrot.jbcrypt.BCrypt;
import java.util.Map;

public class UserRepository {
    private final Map<String, String> users = Map.ofEntries(
            Map.entry("alice", BCrypt.hashpw("pass123", BCrypt.gensalt())),
            Map.entry("bob", BCrypt.hashpw("secret", BCrypt.gensalt())),
            Map.entry("test", BCrypt.hashpw("test", BCrypt.gensalt()))
    );

    public String getPasswordHash(String login) {
        return users.get(login);
    }

    public boolean exists(String login) {
        return users.containsKey(login);
    }
}