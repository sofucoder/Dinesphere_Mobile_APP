package com.example.dinesphere;

public class Review {
    private String reviewText;
    private String customerName;
    private int customerImageResource;

    public Review(String reviewText, String customerName, int customerImageResource) {
        this.reviewText = reviewText;
        this.customerName = customerName;
        this.customerImageResource = customerImageResource;
    }

    public String getReviewText() {
        return reviewText;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getCustomerImageResource() {
        return customerImageResource;
    }
}
