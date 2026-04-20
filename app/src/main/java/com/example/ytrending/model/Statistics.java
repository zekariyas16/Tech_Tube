package com.example.ytrending.model;

import com.google.gson.annotations.SerializedName;

public class Statistics {

    @SerializedName("viewCount")
    private String viewCount;

    @SerializedName("likeCount")
    private String likeCount;

    @SerializedName("commentCount")
    private String commentCount;

    public String getViewCount() {
        return viewCount;
    }

    public String getLikeCount() {
        return likeCount;
    }

    public String getCommentCount() {
        return commentCount;
    }
}