package com.example.dinesphere;

import android.content.Context;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.List;

public class Cart {
    private static Cart instance;
    private List<CartItem> items;
    private DatabaseReference cartRef;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    private Cart() {
        items = new ArrayList<>();
    }

    public static synchronized Cart getInstance() {
        if (instance == null) {
            instance = new Cart();
        }
        return instance;
    }

    public void initCloudCart(Context context) {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            cartRef = FirebaseDatabase.getInstance(DB_URL).getReference("carts").child(uid);
        }
    }

    public void addItem(Food food, String orderType) {
        for (CartItem item : items) {
            if (item.getFood() != null && item.getFood().getName().equals(food.getName()) && item.getOrderType().equals(orderType)) {
                item.setQuantity(item.getQuantity() + 1);
                syncWithCloud();
                return;
            }
        }
        items.add(new CartItem(food, 1, orderType));
        syncWithCloud();
    }

    private void syncWithCloud() {
        if (cartRef != null) {
            cartRef.setValue(items);
        }
    }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    // --- NEW: Total Price for EVERYTHING ---
    public double getTotalPrice() {
        double total = 0;
        for (CartItem item : items) {
            if (item.getFood() != null) {
                total += item.getFood().getPrice() * item.getQuantity();
            }
        }
        return total;
    }

    // Existing: Total Price for specific type
    public double getTotalPrice(String orderType) {
        double total = 0;
        for (CartItem item : items) {
            if (item.getFood() != null && item.getOrderType().equals(orderType)) {
                total += item.getFood().getPrice() * item.getQuantity();
            }
        }
        return total;
    }

    public void clearCart(String orderType) {
        items.removeIf(item -> item.getOrderType().equals(orderType));
        syncWithCloud();
    }
}
