package models;

public class Payment {
    private int orderId;
    private String method;   // e.g., "credit_card", "upi", "wallet"
    private double amount;
    private String status;   // e.g., "pending", "success", "failed"

    // Default constructor
    public Payment() {}

    // Parameterized constructor
    public Payment(int orderId, String method, double amount) {
        this.orderId = orderId;
        this.method = method;
        this.amount = amount;
        this.status = "pending";
    }

    // Getters & Setters
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
