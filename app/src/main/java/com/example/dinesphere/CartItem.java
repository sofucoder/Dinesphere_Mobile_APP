package com.example.dinesphere;

public class CartItem {
    private Food food;
    private int quantity;
    private String orderType;

    // --- CRITICAL: Firebase requires this constructor ---
    public CartItem() {}

    public CartItem(Food food, int quantity, String orderType) {
        this.food = food;
        this.quantity = quantity;
        this.orderType = orderType;
    }

    public Food getFood() { return food; }
    public void setFood(Food food) { this.food = food; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }
}
