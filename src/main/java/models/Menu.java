package models;

import java.util.List;

public class Menu {
    private int restaurantId;
    private List<Item> items;

    // Default constructor
    public Menu() {}

    // Getters & Setters
    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }

    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }

    // Nested class for Menu Item
    public static class Item {
        private int id;
        private String name;
        private double price;
        private boolean available;

        // Default constructor
        public Item() {}

        // Getters & Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }

        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }
    }
}
