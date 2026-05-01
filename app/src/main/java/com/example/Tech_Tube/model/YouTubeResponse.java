package com.example.Tech_Tube.model;


import com.google.gson.annotations.SerializedName;
import java.util.List;

public class YouTubeResponse {

    @SerializedName("items")
    private List<VideoItem> items;

    @SerializedName("nextPageToken")
    private String nextPageToken;

    public List<VideoItem> getItems() {
        return items;
    }

    public String getNextPageToken() {
        return nextPageToken;
    }
}