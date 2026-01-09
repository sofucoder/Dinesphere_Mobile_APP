package com.example.dinesphere;

import java.util.List;

public class Order {
    public String orderId;
    public String userId; // Added to track specific users
    public String name;
    public String phone;
    public String address;
    public String paymentMethod;
    public double totalAmount;
    public String date;
    public String status;
    public String orderType;
    public List<CartItem> items;

    public Order() {}

    public Order(String orderId, String userId, String name, String phone, String address, String paymentMethod, 
                 double totalAmount, String date, String status, String orderType, List<CartItem> items) {
        this.orderId = orderId;
        this.userId = userId;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.paymentMethod = paymentMethod;
        this.totalAmount = totalAmount;
        this.date = date;
        this.status = status;
        this.orderType = orderType;
        this.items = items;
    }
}
