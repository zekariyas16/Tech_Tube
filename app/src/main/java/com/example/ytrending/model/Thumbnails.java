package com.example.ytrending.model;

import com.google.gson.annotations.SerializedName;

public class Thumbnails {

    @SerializedName("medium")
    private Thumbnail medium;

    public Thumbnail getMedium() {
        return medium;
    }
}