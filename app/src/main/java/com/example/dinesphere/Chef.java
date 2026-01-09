package com.example.dinesphere;

public class Chef {
    private String name;
    private String title;
    private int imageResource;

    public Chef(String name, String title, int imageResource) {
        this.name = name;
        this.title = title;
        this.imageResource = imageResource;
    }

    public String getName() {
        return name;
    }

    public String getTitle() {
        return title;
    }

    public int getImageResource() {
        return imageResource;
    }
}
