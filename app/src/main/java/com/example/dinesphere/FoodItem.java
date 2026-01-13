package com.example.dinesphere;

public class FoodItem {
    public String id;
    public String name;
    public double price;
    public String description;
    public String imageUrl;
    public int cookingTime;
    public String category; // NEW: e.g., "Breakfast", "Main", "Drinks"

    public FoodItem() {}

    public FoodItem(String id, String name, double price, String description, String imageUrl, int cookingTime, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
        this.cookingTime = cookingTime;
        this.category = category;
    }
}
