package com.example.dinesphere;

import java.io.Serializable;

public class Food implements Serializable {
    private String name;
    private double price;
    private int imageResource;
    private String description;

    // --- CRITICAL FIX FOR FIREBASE ---
    public Food() {}

    public Food(String name, double price, int imageResource, String description) {
        this.name = name;
        this.price = price;
        this.imageResource = imageResource;
        this.description = description;
    }

    // Getters
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getImageResource() { return imageResource; }
    public String getDescription() { return description; }
}
