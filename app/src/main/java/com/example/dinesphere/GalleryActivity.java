package com.example.dinesphere;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class GalleryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        Toolbar toolbar = findViewById(R.id.toolbar_gallery);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        RecyclerView galleryRecyclerView = findViewById(R.id.galleryRecyclerView);
        galleryRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        List<Integer> galleryImages = new ArrayList<>();
        galleryImages.add(R.drawable.hero_bg);
        galleryImages.add(R.drawable.hero_bg);
        galleryImages.add(R.drawable.hero_bg);
        galleryImages.add(R.drawable.hero_bg);
        galleryImages.add(R.drawable.hero_bg);
        galleryImages.add(R.drawable.hero_bg);

        GalleryAdapter galleryAdapter = new GalleryAdapter(galleryImages);
        galleryRecyclerView.setAdapter(galleryAdapter);
    }
}
