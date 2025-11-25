package com.example.vote_app;

public class VideoItem {
    private int videoResource;
    private String title;

    public VideoItem(int videoResource, String title) {
        this.videoResource = videoResource;
        this.title = title;
    }

    public int getVideoResource() {
        return videoResource;
    }

    public String getTitle() {
        return title;
    }
}