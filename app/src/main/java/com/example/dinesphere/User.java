package com.example.dinesphere;

public class User {
    public String userId;
    public String fullName;
    public String email;
    public String address;
    public String securityPin; // NEW: 4-digit security pin

    public User() {}

    public User(String userId, String fullName, String email, String address) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.address = address;
        this.securityPin = "none"; // Default
    }
}
