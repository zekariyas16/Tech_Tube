package com.example.ytrending.model;

import com.google.gson.annotations.SerializedName;

public class VideoItem {

    @SerializedName("id")
    private Id id;

    @SerializedName("snippet")
    private Snippet snippet;

    public String getVideoId() {
        if (id != null) {
            return id.getVideoId();
        }
        return null;
    }

    public Snippet getSnippet() {
        return snippet;
    }
}