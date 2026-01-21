package com.example.dinesphere;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class MarketingListAdapter extends RecyclerView.Adapter<MarketingListAdapter.MarketingViewHolder> {

    private final List<Object> itemList;
    private final OnItemDeleteListener deleteListener;

    public interface OnItemDeleteListener {
        void onDelete(Object item);
    }

    public MarketingListAdapter(List<Object> itemList, OnItemDeleteListener deleteListener) {
        this.itemList = itemList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public MarketingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_marketing_management, parent, false);
        return new MarketingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MarketingViewHolder holder, int position) {
        Object item = itemList.get(position);
        String title = "", desc = "", url = "";

        if (item instanceof Event) {
            title = ((Event) item).title;
            url = ((Event) item).imageUrl;
            desc = "Upcoming Event";
        } else if (item instanceof Chef) {
            title = ((Chef) item).name;
            desc = ((Chef) item).role;
            url = ((Chef) item).imageUrl;
        } else if (item instanceof Review) {
            title = ((Review) item).customerName;
            desc = ((Review) item).message;
            url = ((Review) item).imageUrl;
        } else if (item instanceof GalleryImage) {
            title = "Gallery Photo";
            desc = "Restaurant Media";
            url = ((GalleryImage) item).imageUrl;
        } else if (item instanceof FoodItem) {
            // --- NEW: Handle Today's Specials (FoodItem) ---
            title = ((FoodItem) item).name;
            desc = ((FoodItem) item).description;
            url = ((FoodItem) item).imageUrl;
        }

        holder.tvTitle.setText(title);
        holder.tvDesc.setText(desc);
        
        Glide.with(holder.itemView.getContext())
                .load(url)
                .placeholder(R.drawable.app_logo)
                .error(R.drawable.app_logo)
                .centerCrop()
                .into(holder.ivThumb);

        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    static class MarketingViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvTitle, tvDesc;
        ImageButton btnDelete;

        public MarketingViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.ivMarketingThumb);
            tvTitle = itemView.findViewById(R.id.tvMarketingTitle);
            tvDesc = itemView.findViewById(R.id.tvMarketingDesc);
            btnDelete = itemView.findViewById(R.id.btnDeleteMarketing);
        }
    }
}
