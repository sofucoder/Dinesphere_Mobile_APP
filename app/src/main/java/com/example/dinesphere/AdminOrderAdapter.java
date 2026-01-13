package com.example.dinesphere;

import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder> {

    private List<Order> orderList;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    public AdminOrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        
        holder.tvOrderId.setText("Order ID: " + (order.orderId != null && order.orderId.length() >= 5 ? 
                order.orderId.substring(order.orderId.length() - 5) : order.orderId));
        holder.tvDate.setText(order.date);
        holder.tvName.setText("Customer: " + order.name);
        holder.tvTotal.setText(String.format("Total: %.2f Birr", order.totalAmount));

        // --- UPDATED STATUS SYNC: Main Admin List ---
        if ("Order confirmed by Cafe".equals(order.status) || "Seen".equals(order.status)) {
            holder.tvStatus.setText("Confirmed");
            holder.tvStatus.setTextColor(Color.GREEN);
        } else {
            holder.tvStatus.setText("Preparing...");
            holder.tvStatus.setTextColor(Color.parseColor("#B89860")); // Brand Gold
        }

        holder.btnViewItems.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), AdminOrderDetailActivity.class);
            intent.putExtra("order_id", order.orderId);
            v.getContext().startActivity(intent);
        });

        holder.btnDeleteOrder.setOnClickListener(v -> {
            FirebaseDatabase.getInstance(DB_URL).getReference("orders")
                    .child(order.orderId).removeValue()
                    .addOnSuccessListener(aVoid -> Toast.makeText(v.getContext(), "Order History Removed", Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvDate, tvName, tvTotal, tvStatus;
        Button btnViewItems;
        ImageButton btnDeleteOrder;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvDate = itemView.findViewById(R.id.tvOrderDate);
            tvName = itemView.findViewById(R.id.tvCustomerName);
            tvTotal = itemView.findViewById(R.id.tvOrderTotal);
            tvStatus = itemView.findViewById(R.id.tvOrderStatus);
            btnViewItems = itemView.findViewById(R.id.btnViewItems);
            btnDeleteOrder = itemView.findViewById(R.id.btnDeleteOrder);
        }
    }
}
