package com.example.dinesphere;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;

public class SpecialContentFragment extends Fragment {

    private static final String ARG_TITLE = "title";
    private static final String ARG_DESCRIPTION = "description";
    private static final String ARG_IMAGE_URL = "image_url";

    public static SpecialContentFragment newInstance(String title, String description, String imageUrl) {
        SpecialContentFragment fragment = new SpecialContentFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITLE, title);
        args.putString(ARG_DESCRIPTION, description);
        args.putString(ARG_IMAGE_URL, imageUrl);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_special_content, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            TextView titleTextView = view.findViewById(R.id.specialTitleTextView);
            TextView descriptionTextView = view.findViewById(R.id.specialDescriptionTextView);
            ImageView imageView = view.findViewById(R.id.specialImageView);

            titleTextView.setText(getArguments().getString(ARG_TITLE));
            descriptionTextView.setText(getArguments().getString(ARG_DESCRIPTION));
            
            String imgUrl = getArguments().getString(ARG_IMAGE_URL);
            
            // --- NEW: Dynamic Loading with Glide ---
            if (imgUrl != null && !imgUrl.isEmpty()) {
                Glide.with(this)
                        .load(imgUrl)
                        .placeholder(R.drawable.hero_bg)
                        .error(R.drawable.hero_bg)
                        .centerCrop()
                        .into(imageView);
            } else {
                imageView.setImageResource(R.drawable.hero_bg);
            }
        }
    }
}
