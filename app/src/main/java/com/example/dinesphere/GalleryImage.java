package com.example.dinesphere;

public class GalleryImage {
    public String id;
    public String imageUrl;

    // Required for Firebase
    public GalleryImage() {}

    public GalleryImage(String id, String imageUrl) {
        this.id = id;
        this.imageUrl = imageUrl;
    }
}
