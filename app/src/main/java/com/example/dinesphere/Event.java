package com.example.dinesphere;

public class Event {
    private String title;
    private int imageResource;

    public Event(String title, int imageResource) {
        this.title = title;
        this.imageResource = imageResource;
    }

    public String getTitle() {
        return title;
    }

    public int getImageResource() {
        return imageResource;
    }
}
