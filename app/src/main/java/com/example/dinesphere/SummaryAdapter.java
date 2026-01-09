package com.example.dinesphere;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SummaryAdapter extends RecyclerView.Adapter<SummaryAdapter.SummaryViewHolder> {

    private final List<CartItem> paidItems;

    public SummaryAdapter(List<CartItem> paidItems) {
        this.paidItems = paidItems;
    }

    @NonNull
    @Override
    public SummaryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.summary_item_layout, parent, false);
        return new SummaryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SummaryViewHolder holder, int position) {
        CartItem item = paidItems.get(position);
        String itemDetails = item.getQuantity() + " x " + item.getFood().getName();
        String itemPrice = String.format("%.2f Birr", item.getFood().getPrice() * item.getQuantity());

        holder.itemDetailsTextView.setText(itemDetails);
        holder.itemPriceTextView.setText(itemPrice);
    }

    @Override
    public int getItemCount() {
        return paidItems.size();
    }

    static class SummaryViewHolder extends RecyclerView.ViewHolder {
        TextView itemDetailsTextView;
        TextView itemPriceTextView;

        public SummaryViewHolder(@NonNull View itemView) {
            super(itemView);
            itemDetailsTextView = itemView.findViewById(R.id.itemDetailsTextView);
            itemPriceTextView = itemView.findViewById(R.id.itemPriceTextView);
        }
    }
}
