package com.example.dinesphere;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class DinesphereApplication extends Application {

    private final String ADMIN_EMAIL = "dinesphere1@gmail.com";
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";
    private boolean isAppReadyForNotifications = false;

    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
        FirebaseDatabase.getInstance(DB_URL).setPersistenceEnabled(true);

        setupGlobalListeners();
        
        // Delay notification activation by 3 seconds to skip existing orders on startup
        new Handler(Looper.getMainLooper()).postDelayed(() -> isAppReadyForNotifications = true, 3000);
    }

    private void setupGlobalListeners() {
        FirebaseAuth.getInstance().addAuthStateListener(firebaseAuth -> {
            FirebaseUser user = firebaseAuth.getCurrentUser();
            if (user != null) {
                startOrderObservers(user);
            }
        });
    }

    private void startOrderObservers(FirebaseUser user) {
        DatabaseReference db = FirebaseDatabase.getInstance(DB_URL).getReference();

        // 1. ADMIN Observer (Only pings for NEW orders after app start)
        if (ADMIN_EMAIL.equalsIgnoreCase(user.getEmail())) {
            db.child("orders").addChildEventListener(new ChildEventListener() {
                @Override
                public void onChildAdded(@NonNull DataSnapshot snapshot, String prevChildKey) {
                    if (isAppReadyForNotifications) {
                        Order order = snapshot.getValue(Order.class);
                        if (order != null) {
                            showGlobalNotification("New Order Received!", "Customer: " + order.name);
                        }
                    }
                }
                @Override public void onChildChanged(@NonNull DataSnapshot s, String p) {}
                @Override public void onChildRemoved(@NonNull DataSnapshot s) {}
                @Override public void onChildMoved(@NonNull DataSnapshot s, String p) {}
                @Override public void onCancelled(@NonNull DatabaseError e) {}
            });
        }

        // 2. USER Observer (Pings when status changes)
        db.child("user_history").child(user.getUid()).addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, String prevChildKey) {
                Order order = snapshot.getValue(Order.class);
                if (order != null) {
                    showGlobalNotification("Order Update", "Your order status is now: " + order.status);
                }
            }
            @Override public void onChildAdded(@NonNull DataSnapshot s, String p) {}
            @Override public void onChildRemoved(@NonNull DataSnapshot s) {}
            @Override public void onChildMoved(@NonNull DataSnapshot s, String p) {}
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }

    private void showGlobalNotification(String title, String message) {
        String channelId = "dinesphere_pings";
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "DineSphere Alerts", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.app_logo)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
