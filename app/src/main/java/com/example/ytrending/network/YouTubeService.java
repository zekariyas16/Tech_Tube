package com.example.ytrending.network;

import com.example.ytrending.model.YouTubeResponse;
import com.example.ytrending.model.VideoStatsResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface YouTubeService {

    @GET("search")
    Call<YouTubeResponse> searchVideos(
            @Query("part") String part,
            @Query("q") String query,
            @Query("type") String type,
            @Query("maxResults") int maxResults,
            @Query("pageToken") String pageToken,
            @Query("key") String apiKey
    );
    @GET("videos")
    Call<VideoStatsResponse> getVideoStatistics(
            @Query("part") String part,
            @Query("id") String videoIds,
            @Query("key") String apiKey
    );
}