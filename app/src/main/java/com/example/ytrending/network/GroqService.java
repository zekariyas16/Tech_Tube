package com.example.ytrending.network;

import com.example.ytrending.model.GroqRequest;
import com.example.ytrending.model.GroqResponse;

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