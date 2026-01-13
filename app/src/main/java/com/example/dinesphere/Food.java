package com.example.dinesphere;

public class Food {
    private String name;
    private double price;
    private int imageResourceId;
    private String description;

    // --- CRITICAL: No-argument constructor for Firebase ---
    public Food() {}

    public Food(String name, double price, int imageResourceId, String description) {
        this.name = name;
        this.price = price;
        this.imageResourceId = imageResourceId;
        this.description = description;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getImageResourceId() { return imageResourceId; }
    public void setImageResourceId(int imageResourceId) { this.imageResourceId = imageResourceId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
