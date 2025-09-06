package models;

import java.util.List;

public class Order {
    private int userId;
    private List<OrderItem> items;
    private String status; // e.g., "pending", "completed", "cancelled"

    // Default constructor
    public Order() {}

    // Parameterized constructor
    public Order(int userId, List<OrderItem> items) {
        this.userId = userId;
        this.items = items;
        this.status = "pending";
    }

    // Getters & Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
