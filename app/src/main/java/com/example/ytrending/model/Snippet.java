package com.example.ytrending.model;


import com.google.gson.annotations.SerializedName;

public class Snippet {

    @SerializedName("title")
    private String title;

    @SerializedName("channelTitle")
    private String channelTitle;

    @SerializedName("thumbnails")
    private Thumbnails thumbnails;
    @SerializedName("publishedAt")
    private String publishedAt;

    public String getPublishedAt() {
        return publishedAt;
    }

    public String getTitle() {
        return title;
    }

    public String getChannelTitle() {
        return channelTitle;
    }

    public Thumbnails getThumbnails() {
        return thumbnails;
    }
}