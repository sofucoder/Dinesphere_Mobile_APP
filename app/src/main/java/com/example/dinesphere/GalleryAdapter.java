package com.example.dinesphere;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.GalleryViewHolder> {

    private final List<GalleryImage> galleryList;

    public GalleryAdapter(List<GalleryImage> galleryList) {
        this.galleryList = galleryList;
    }

    @NonNull
    @Override
    public GalleryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.gallery_item, parent, false);
        return new GalleryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GalleryViewHolder holder, int position) {
        if (galleryList == null || galleryList.isEmpty()) return;

        // --- CIRCULAR LOGIC: Use modulo to loop through the list ---
        GalleryImage item = galleryList.get(position % galleryList.size());
        
        if (item != null && item.imageUrl != null) {
            Glide.with(holder.itemView.getContext())
                    .load(item.imageUrl)
                    .placeholder(R.drawable.hero_bg)
                    .error(R.drawable.hero_bg)
                    .centerCrop()
                    .into(holder.imageView);
        }
    }

    @Override
    public int getItemCount() {
        // --- CIRCULAR LOGIC: Return a large value for infinite scrolling ---
        return (galleryList != null && !galleryList.isEmpty()) ? Integer.MAX_VALUE : 0;
    }

    static class GalleryViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        public GalleryViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = (ImageView) itemView;
        }
    }
}
