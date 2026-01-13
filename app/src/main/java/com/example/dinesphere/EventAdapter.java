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

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private final List<Event> eventList;

    public EventAdapter(List<Event> eventList) {
        this.eventList = eventList;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.event_item, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        if (eventList.isEmpty()) return;
        
        // Use modulo for infinite scroll logic
        Event event = eventList.get(position % eventList.size());
        holder.eventTitle.setText(event.title);

        // --- NEW: Load Cloud Image using Glide ---
        if (event.imageUrl != null && !event.imageUrl.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(event.imageUrl)
                    .placeholder(R.drawable.hero_bg)
                    .error(R.drawable.hero_bg)
                    .centerCrop()
                    .into(holder.eventImage);
        } else {
            holder.eventImage.setImageResource(R.drawable.hero_bg);
        }
    }

    @Override
    public int getItemCount() {
        // Return a large value for infinite scrolling, only if list is not empty
        return (eventList != null && !eventList.isEmpty()) ? Integer.MAX_VALUE : 0;
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        ImageView eventImage;
        TextView eventTitle;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            eventImage = itemView.findViewById(R.id.eventImageView);
            eventTitle = itemView.findViewById(R.id.eventTitleTextView);
        }
    }
}
