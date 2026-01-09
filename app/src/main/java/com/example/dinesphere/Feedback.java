package com.example.dinesphere;

public class Feedback {
    public String id;
    public String email;
    public String message;
    public String date;

    public Feedback() {} // For Firebase

    public Feedback(String id, String email, String message, String date) {
        this.id = id;
        this.email = email;
        this.message = message;
        this.date = date;
    }
}
