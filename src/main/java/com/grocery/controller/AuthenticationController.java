package com.grocery.controller;

import com.grocery.model.User;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AuthenticationController {
    private final Map<String, User> users = new HashMap<>();

    public AuthenticationController() {
        register(new User("admin", "MANAGER", Integer.toHexString("admin123".hashCode())));
        register(new User("delivery", "DISPATCH", Integer.toHexString("deliver123".hashCode())));
    }

    public void register(User user) {
        users.put(user.getUsername(), user);
    }

    public Optional<User> login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.verifyPassword(password)) {
            return Optional.of(user);
        }
        return Optional.empty();
    }
}

