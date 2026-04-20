package com.example.ytrending;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ytrending.adapter.VideoAdapter;
import com.example.ytrending.model.VideoItem;
import com.example.ytrending.model.YouTubeResponse;
import com.example.ytrending.network.RetrofitClient;
import com.example.ytrending.network.YouTubeService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String API_KEY = "AIzaSyB9Gq4p4xa2Qz6P-eokasVPoPvpRMOvYvg";

    private RecyclerView recyclerView;
    private VideoAdapter adapter;
    private List<VideoItem> videoList = new ArrayList<>();
    private String nextPageToken = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new VideoAdapter(this, videoList);
        recyclerView.setAdapter(adapter);

        fetchTrendingVideos(null);
    }

    private void fetchTrendingVideos(String pageToken) {

        YouTubeService service = RetrofitClient
                .getClient()
                .create(YouTubeService.class);

        Call<YouTubeResponse> call = service.getTrendingVideos(
                "snippet,statistics",
                "mostPopular",
                "US",
                10,
                pageToken,
                API_KEY
        );

        call.enqueue(new Callback<YouTubeResponse>() {
            @Override
            public void onResponse(Call<YouTubeResponse> call, Response<YouTubeResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    videoList.addAll(response.body().getItems());
                    adapter.notifyDataSetChanged();

                    nextPageToken = response.body().getNextPageToken();
                }
            }

            @Override
            public void onFailure(Call<YouTubeResponse> call, Throwable t) {
                Log.e("API_ERROR", t.getMessage());
            }
        });
    }
}