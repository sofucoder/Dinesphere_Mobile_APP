package com.example.dinesphere;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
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
        if (order == null) return;

        holder.tvDate.setText(order.date);
        holder.tvTotal.setText(String.format("Total: %.2f Birr", order.totalAmount));
        holder.tvOrderType.setText(order.orderType != null ? order.orderType : "Order");

        // --- NEW: Format Item Summary (e.g., Burger x2, Coffee x1) ---
        StringBuilder itemsSummary = new StringBuilder("Items: ");
        if (order.items != null && !order.items.isEmpty()) {
            for (int i = 0; i < order.items.size(); i++) {
                CartItem item = order.items.get(i);
                if (item.getFood() != null) {
                    itemsSummary.append(item.getFood().getName())
                                .append(" x")
                                .append(item.getQuantity());
                    if (i < order.items.size() - 1) {
                        itemsSummary.append(", ");
                    }
                }
            }
        } else {
            itemsSummary.append("No items details");
        }
        holder.tvItems.setText(itemsSummary.toString());

        // Status coloring
        if ("Order confirmed by Cafe".equals(order.status) || "Seen".equals(order.status)) {
            holder.tvStatus.setText("Order confirmed by Cafe");
            holder.tvStatus.setTextColor(Color.GREEN);
        } else {
            holder.tvStatus.setText("Preparing your food...");
            holder.tvStatus.setTextColor(Color.parseColor("#B89860"));
        }

        holder.btnDelete.setOnClickListener(v -> {
            String uid = FirebaseAuth.getInstance().getUid();
            if (uid != null) {
                FirebaseDatabase.getInstance(DB_URL).getReference("user_history")
                        .child(uid).child(order.orderId).removeValue()
                        .addOnSuccessListener(aVoid -> Toast.makeText(v.getContext(), "History Removed", Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class UserOrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvTotal, tvStatus, tvOrderType, tvItems;
        ImageButton btnDelete;

        public UserOrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvUserOrderDate);
            tvTotal = itemView.findViewById(R.id.tvUserOrderTotal);
            tvStatus = itemView.findViewById(R.id.tvUserOrderStatus);
            tvOrderType = itemView.findViewById(R.id.tvUserOrderType);
            tvItems = itemView.findViewById(R.id.tvUserOrderItems);
            btnDelete = itemView.findViewById(R.id.btnDeleteUserOrder);
        }
    }
}
