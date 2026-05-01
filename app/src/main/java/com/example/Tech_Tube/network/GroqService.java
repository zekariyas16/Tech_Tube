package com.example.Tech_Tube.network;

import com.example.Tech_Tube.model.GroqRequest;
import com.example.Tech_Tube.model.GroqResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface GroqService {

    @POST("chat/completions")
    Call<GroqResponse> classifyQuery(
            @Header("Authorization") String authHeader,
            @Body GroqRequest request
    );
}