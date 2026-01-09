package com.example.dinesphere;

public class User {
    public String userId;
    public String fullName;
    public String email;
    public String phone;

    public User() {} // For Firebase

    public User(String userId, String fullName, String email, String phone) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }
}
