package com.example.ytrending.model;

import com.google.gson.annotations.SerializedName;

public class VideoStatsItem {

    @SerializedName("id")
    private String id;

    @SerializedName("statistics")
    private Statistics statistics;

    public String getId() {
        return id;
    }

    public Statistics getStatistics() {
        return statistics;
    }
}