package com.example.dinesphere;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class ChefAdapter extends RecyclerView.Adapter<ChefAdapter.ChefViewHolder> {

    private final List<Chef> chefList;

    public ChefAdapter(List<Chef> chefList) {
        this.chefList = chefList;
    }

    @NonNull
    @Override
    public ChefViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chef_item, parent, false);
        return new ChefViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChefViewHolder holder, int position) {
        if (chefList == null || chefList.isEmpty()) return;

        // Use modulo for infinite scroll
        Chef chef = chefList.get(position % chefList.size());
        holder.chefName.setText(chef.name);
        holder.chefTitle.setText(chef.role);

        // Load image from cloud URL
        if (chef.imageUrl != null && !chef.imageUrl.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(chef.imageUrl)
                    .placeholder(R.drawable.hero_bg)
                    .centerCrop()
                    .into(holder.chefImage);
        } else {
            holder.chefImage.setImageResource(R.drawable.hero_bg);
        }
    }

    @Override
    public int getItemCount() {
        return (chefList != null && !chefList.isEmpty()) ? Integer.MAX_VALUE : 0;
    }

    static class ChefViewHolder extends RecyclerView.ViewHolder {
        ImageView chefImage;
        TextView chefName, chefTitle;

        public ChefViewHolder(@NonNull View itemView) {
            super(itemView);
            chefImage = itemView.findViewById(R.id.chefImageView);
            chefName = itemView.findViewById(R.id.chefNameTextView);
            chefTitle = itemView.findViewById(R.id.chefTitleTextView);
        }
    }
}
