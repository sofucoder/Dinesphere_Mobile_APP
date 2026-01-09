package com.example.dinesphere;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class UserOrderAdapter extends RecyclerView.Adapter<UserOrderAdapter.UserOrderViewHolder> {

    private List<Order> orderList;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    public UserOrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public UserOrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_order, parent, false);
        return new UserOrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserOrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        
        holder.tvDate.setText(order.date);
        holder.tvTotal.setText(String.format("Total: %.2f Birr", order.totalAmount));

        // --- NEW: Friendly Customer Labels ---
        if ("Seen".equals(order.status)) {
            holder.tvStatus.setText("Order confirmed by Cafe");
            holder.tvStatus.setTextColor(Color.GREEN);
        } else {
            holder.tvStatus.setText("Preparing your order...");
            holder.tvStatus.setTextColor(Color.parseColor("#B89860")); // Brand Gold
        }

        holder.btnDelete.setOnClickListener(v -> {
            SharedPreferences prefs = v.getContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
            String userId = prefs.getString("user_full_name", "GuestUser");

            FirebaseDatabase.getInstance(DB_URL).getReference("user_history")
                    .child(userId).child(order.orderId).removeValue()
                    .addOnSuccessListener(aVoid -> Toast.makeText(v.getContext(), "History Removed", Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class UserOrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvTotal, tvStatus;
        ImageButton btnDelete;

        public UserOrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvUserOrderDate);
            tvTotal = itemView.findViewById(R.id.tvUserOrderTotal);
            tvStatus = itemView.findViewById(R.id.tvUserOrderStatus);
            btnDelete = itemView.findViewById(R.id.btnDeleteUserOrder);
        }
    }
}
