package com.example.dinesphere;

import java.io.Serializable;

public class CartItem implements Serializable {
    private Food food;
    private int quantity;
    private String orderType;

    // --- CRITICAL FIX FOR FIREBASE ---
    public CartItem() {}

    public CartItem(Food food, int quantity, String orderType) {
        this.food = food;
        this.quantity = quantity;
        this.orderType = orderType;
    }

    public Food getFood() {
        return food;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getOrderType() {
        return orderType;
    }
}
