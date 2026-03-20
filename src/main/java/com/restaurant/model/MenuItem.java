package com.restaurant.model;

public class MenuItem {
    private int id;
    private String name;
    private String description;
    private double price;
    private String category;
    private boolean available;
    private String imageEmoji;

    public MenuItem() {}

    public MenuItem(String name, String description, double price, String category, String imageEmoji) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.available = true;
        this.imageEmoji = imageEmoji;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getImageEmoji() { return imageEmoji; }
    public void setImageEmoji(String imageEmoji) { this.imageEmoji = imageEmoji; }

    @Override
    public String toString() {
        return name + " - Rs. " + String.format("%.2f", price);
    }
}
