package com.example.Tech_Tube.model;

import com.google.gson.annotations.SerializedName;

public class VideoItem {

    @SerializedName("id")
    private Id id;

    @SerializedName("snippet")
    private Snippet snippet;

    @SerializedName("statistics")
    private Statistics statistics;


    public String getVideoId() {
        if (id != null) {
            return id.getVideoId();
        }
        return null;
    }

    public Snippet getSnippet() {

        return snippet;
    }

    public Statistics getStatistics() {
        return statistics;
    }

    public void setStatistics(Statistics statistics) {
        this.statistics = statistics;
    }
}