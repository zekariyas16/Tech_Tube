package com.example.Tech_Tube.model;

import com.google.gson.annotations.SerializedName;

public class Thumbnails {
    @SerializedName("medium")
    private Thumbnail medium;

    @SerializedName("high")
    private Thumbnail high;

    public String getBestThumbnailUrl() {

        if (high != null && high.getUrl() != null) {
            return high.getUrl();
        }
        if (medium != null && medium.getUrl() != null) {
            return medium.getUrl();
        }
        return null;
    }
}
