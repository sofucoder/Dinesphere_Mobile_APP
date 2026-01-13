package com.example.dinesphere;

public class Review {
    public String id;
    public String message;
    public String customerName;
    public String imageUrl; // URL from cloud

    public Review() {}

    public Review(String id, String message, String customerName, String imageUrl) {
        this.id = id;
        this.message = message;
        this.customerName = customerName;
        this.imageUrl = imageUrl;
    }
}
