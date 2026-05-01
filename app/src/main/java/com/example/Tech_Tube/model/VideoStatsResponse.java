package com.example.Tech_Tube.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class VideoStatsResponse {

    @SerializedName("items")
    private List<VideoStatsItem> items;

    public List<VideoStatsItem> getItems() {
        return items;
    }
}