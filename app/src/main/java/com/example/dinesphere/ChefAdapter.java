package com.example.dinesphere;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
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
        // Use modulo to loop through the list
        Chef chef = chefList.get(position % chefList.size());
        holder.chefName.setText(chef.getName());
        holder.chefTitle.setText(chef.getTitle());
        holder.chefImage.setImageResource(chef.getImageResource());
    }

    @Override
    public int getItemCount() {
        // Return a large value to simulate infinite scrolling
        return Integer.MAX_VALUE;
    }

    static class ChefViewHolder extends RecyclerView.ViewHolder {
        ImageView chefImage;
        TextView chefName;
        TextView chefTitle;

        public ChefViewHolder(@NonNull View itemView) {
            super(itemView);
            chefImage = itemView.findViewById(R.id.chefImageView);
            chefName = itemView.findViewById(R.id.chefNameTextView);
            chefTitle = itemView.findViewById(R.id.chefTitleTextView);
        }
    }
}
