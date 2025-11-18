package com.grocery.model;

import java.util.Objects;

public class User {
    private final String username;
    private final String role;
    private final String passwordHash;

    public User(String username, String role, String passwordHash) {
        this.username = Objects.requireNonNull(username);
        this.role = Objects.requireNonNull(role);
        this.passwordHash = Objects.requireNonNull(passwordHash);
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean verifyPassword(String password) {
        return passwordHash.equals(Integer.toHexString(password.hashCode()));
    }
}

