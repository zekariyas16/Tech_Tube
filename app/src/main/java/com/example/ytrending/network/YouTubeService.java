package com.example.ytrending.network;


import com.example.ytrending.model.YouTubeResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface YouTubeService {

    @GET("videos")
    Call<YouTubeResponse> getTrendingVideos(
            @Query("part") String part,
            @Query("chart") String chart,
            @Query("regionCode") String regionCode,
            @Query("maxResults") int maxResults,
            @Query("pageToken") String pageToken,
            @Query("key") String apiKey
    );
}