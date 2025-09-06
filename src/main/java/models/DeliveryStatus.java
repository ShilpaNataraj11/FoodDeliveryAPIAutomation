package models;

public class DeliveryStatus {
    private int orderId;
    private String status; // e.g., "pending", "dispatched", "on_the_way", "delivered"
    private String deliveryPerson;
    private String currentLocation;

    // Default constructor
    public DeliveryStatus() {}

    // Parameterized constructor
    public DeliveryStatus(int orderId, String status, String deliveryPerson, String currentLocation) {
        this.orderId = orderId;
        this.status = status;
        this.deliveryPerson = deliveryPerson;
        this.currentLocation = currentLocation;
    }

    // Getters & Setters
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDeliveryPerson() { return deliveryPerson; }
    public void setDeliveryPerson(String deliveryPerson) { this.deliveryPerson = deliveryPerson; }

    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }
}
