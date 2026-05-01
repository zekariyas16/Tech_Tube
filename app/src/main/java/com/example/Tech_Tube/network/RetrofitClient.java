package com.example.Tech_Tube.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;


/*Sends HTTP requests (GET, POST)
Converts JSON → Java objects
Handles background threading automatically*/
public class RetrofitClient {

    private static Retrofit retrofit;

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl("https://www.googleapis.com/youtube/v3/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}