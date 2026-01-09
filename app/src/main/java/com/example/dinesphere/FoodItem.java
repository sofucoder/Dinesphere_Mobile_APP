package com.example.dinesphere;

public class FoodItem {
    public String id;
    public String name;
    public double price;
    public String description;
    public String imageUrl;
    public int cookingTime;

    // Empty constructor for Firebase
    public FoodItem() {}

    public FoodItem(String id, String name, double price, String description, String imageUrl, int cookingTime) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
        this.cookingTime = cookingTime;
    }
}
