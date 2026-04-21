package com.messenger.server.auth;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    private final UserRepository repo = new UserRepository();
    private final AuthService service = new AuthService(repo);

    @Test
    void validLogin() {
        assertTrue(service.authenticate("alice", "pass123"));
        assertTrue(service.authenticate("bob", "secret"));
    }

    @Test
    void invalidLogin() {
        assertFalse(service.authenticate("alice", "wrong"));
        assertFalse(service.authenticate("unknown", "any"));
    }
}