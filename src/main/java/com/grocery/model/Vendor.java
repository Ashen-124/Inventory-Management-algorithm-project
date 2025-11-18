package com.grocery.model;

import java.util.Objects;

public class Vendor {
    private final String id;
    private final String name;
    private final String contactNumber;

    public Vendor(String id, String name, String contactNumber) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.contactNumber = Objects.requireNonNull(contactNumber);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }
}

