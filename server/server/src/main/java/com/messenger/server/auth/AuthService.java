package com.messenger.server.auth;

import com.messenger.server.logging.LogConfig;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;

public class AuthService {
    private static final Logger log = LogConfig.get(AuthService.class);
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean authenticate(String login, String password) {
        String hash = userRepository.getPasswordHash(login);
        boolean ok = hash != null && BCrypt.checkpw(password, hash);
        log.info("Auth: {} -> {}", login, ok ? "OK" : "FAIL");
        return ok;
    }
}