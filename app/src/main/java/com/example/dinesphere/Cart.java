package com.example.dinesphere;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class Cart {
    private static Cart instance;
    private final List<CartItem> items;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";
    private DatabaseReference userCartRef;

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
        SharedPreferences prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String userId = prefs.getString("user_full_name", "GuestUser");
        
        userCartRef = FirebaseDatabase.getInstance(DB_URL).getReference("carts").child(userId);
        
        userCartRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                items.clear();
                for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                    CartItem item = itemSnapshot.getValue(CartItem.class);
                    if (item != null) items.add(item);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    public void addItem(Food food, String orderType) {
        for (CartItem item : items) {
            if (item.getFood().getName().equals(food.getName()) && item.getOrderType().equals(orderType)) {
                item.setQuantity(item.getQuantity() + 1);
                updateCloud();
                return;
            }
        }
        items.add(new CartItem(food, 1, orderType));
        updateCloud();
    }

    public void removeItem(CartItem item) {
        items.remove(item);
        updateCloud();
    }

    private void updateCloud() {
        if (userCartRef != null) {
            userCartRef.setValue(items);
        }
    }

    public List<CartItem> getItems() {
        return items;
    }

    public double getTotalPrice() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getFood().getPrice() * item.getQuantity();
        }
        return total;
    }

    public double getTotalPrice(String orderType) {
        double total = 0;
        for (CartItem item : items) {
            if (item.getOrderType().equals(orderType)) {
                total += item.getFood().getPrice() * item.getQuantity();
            }
        }
        return total;
    }

    public void clearCart(String checkoutType) {
        String type = checkoutType.contains("Dine-in") ? "Dine-in" : "Delivery";
        items.removeIf(item -> item.getOrderType().equals(type));
        updateCloud();
    }
}
