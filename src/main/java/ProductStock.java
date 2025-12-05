package main.java;

import java.util.Objects;

public class ProductStock {
    private String productId;
    private String location;
    private int onHand;
    private int reserved;
    private int reorderThreshold;
    private int maxCapacity;

    public ProductStock(String productId, String location, int onHand, int reorderThreshold, int maxCapacity) {
        if (productId == null || location == null || location.trim().isEmpty() || onHand < 0 || onHand > maxCapacity)
            throw new IllegalArgumentException("Invalid constructor parameters");
        this.productId = productId;
        this.location = location;
        this.onHand = onHand;
        this.reserved = 0;
        this.reorderThreshold = reorderThreshold;
        this.maxCapacity = maxCapacity;
    }

    public String getProductId() {
        return productId;
    }

    public String getLocation() {
        return location;
    }

    public int getOnHand() {
        return onHand;
    }

    public int getReserved() {
        return reserved;
    }

    public int getReorderThreshold() {
        return reorderThreshold;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getAvailable() {
        return onHand - reserved;
    }

    public void changeLocation(String newLocation) {
        if (newLocation == null || newLocation.trim().isEmpty())
            throw new IllegalArgumentException("Invalid location");
        this.location = newLocation;
    }

    public void addStock(int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");
        if (onHand + amount > maxCapacity)
            throw new IllegalStateException("Exceeds max capacity");
        onHand += amount;
    }

    public void reserve(int amount) {
        if (amount <= 0 || amount > getAvailable())
            throw new IllegalArgumentException("Invalid reservation amount");
        reserved += amount;
    }

    public void releaseReservation(int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");
        if (amount > reserved)
            throw new IllegalStateException("Cannot release more than reserved");
        reserved -= amount;
    }

    public void shipReserved(int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");
        if (amount > reserved)
            throw new IllegalStateException("Not enough reserved stock");
        if (amount > onHand)
            throw new IllegalStateException("Not enough on-hand stock");
        reserved -= amount;
        onHand -= amount;
    }

    public void removeDamaged(int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");
        if (amount > onHand)
            throw new IllegalStateException("Cannot remove more than on-hand");
        onHand -= amount;
        if (reserved > onHand) {
            reserved = onHand;
        }
    }

    public boolean isReorderNeeded() {
        return getAvailable() < reorderThreshold;
    }

    public void updateReorderThreshold(int newThreshold) {
        if (newThreshold < 0 || newThreshold > maxCapacity)
            throw new IllegalArgumentException("Invalid threshold");
        this.reorderThreshold = newThreshold;
    }

    public void updateMaxCapacity(int newCapacity) {
        if (newCapacity <= 0)
            throw new IllegalArgumentException("Capacity must be positive");
        if (newCapacity < onHand)
            throw new IllegalStateException("New capacity less than current stock");
        this.maxCapacity = newCapacity;
        if (reorderThreshold > newCapacity) {
            reorderThreshold = newCapacity;
        }
    }

    @Override
    public String toString() {
        return "ProductStock{" +
                "productId='" + productId + '\'' +
                ", location='" + location + '\'' +
                ", onHand=" + onHand +
                ", reserved=" + reserved +
                ", reorderThreshold=" + reorderThreshold +
                ", maxCapacity=" + maxCapacity +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ProductStock that = (ProductStock) obj;
        return onHand == that.onHand &&
               reserved == that.reserved &&
               reorderThreshold == that.reorderThreshold &&
               maxCapacity == that.maxCapacity &&
               Objects.equals(productId, that.productId) &&
               Objects.equals(location, that.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, location, onHand, reserved, reorderThreshold, maxCapacity);
    }
}
