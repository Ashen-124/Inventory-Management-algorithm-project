package com.grocery.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class DeliveryRequest {
    private final String requestId;
    private final String customerName;
    private final String address;
    private final List<String> items;
    private final double totalAmount;
    private final LocalDateTime createdAt;

    public DeliveryRequest(String requestId, String customerName, String address, List<String> items, double totalAmount,
            LocalDateTime createdAt) {
        this.requestId = Objects.requireNonNull(requestId);
        this.customerName = Objects.requireNonNull(customerName);
        this.address = Objects.requireNonNull(address);
        this.items = List.copyOf(items);
        this.totalAmount = totalAmount;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getAddress() {
        return address;
    }

    public List<String> getItems() {
        return items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "DeliveryRequest{" +
                "requestId='" + requestId + '\'' +
                ", customerName='" + customerName + '\'' +
                ", address='" + address + '\'' +
                ", items=" + items +
                ", totalAmount=" + totalAmount +
                ", createdAt=" + createdAt +
                '}';
    }
}

