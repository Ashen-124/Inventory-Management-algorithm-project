package com.grocery.model;

import java.util.Objects;

public class InventoryItem {
    private final String id;
    private String name;
    private String category;
    private int quantity;
    private double pricePerUnit;
    private int reorderThreshold;
    private String vendorId;

    public InventoryItem(String id, String name, String category, int quantity, double pricePerUnit,
            int reorderThreshold, String vendorId) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.category = Objects.requireNonNull(category, "category");
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        this.reorderThreshold = reorderThreshold;
        this.vendorId = vendorId;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = Objects.requireNonNull(category);
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }

    public double getPricePerUnit() {
        return pricePerUnit;
    }

    public void setPricePerUnit(double pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
    }

    public int getReorderThreshold() {
        return reorderThreshold;
    }

    public void setReorderThreshold(int reorderThreshold) {
        this.reorderThreshold = reorderThreshold;
    }

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public boolean requiresRestock() {
        return quantity <= reorderThreshold;
    }

    public void adjustQuantity(int delta) {
        this.quantity = Math.max(0, this.quantity + delta);
    }

    public double totalValue() {
        return quantity * pricePerUnit;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        InventoryItem that = (InventoryItem) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "InventoryItem{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", quantity=" + quantity +
                ", pricePerUnit=" + pricePerUnit +
                ", reorderThreshold=" + reorderThreshold +
                ", vendorId='" + vendorId + '\'' +
                '}';
    }
}

