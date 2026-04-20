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

    private boolean isLoading = false;
    private boolean isLastPage = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new VideoAdapter(this, videoList);
        recyclerView.setAdapter(adapter);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager =
                        (LinearLayoutManager) recyclerView.getLayoutManager();

                if (layoutManager == null) return;

                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                if (!isLoading && !isLastPage) {

                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                            && firstVisibleItemPosition >= 0) {

                        fetchTrendingVideos(nextPageToken);
                    }
                }
            }
        });
        fetchTrendingVideos(null);
    }

    private void fetchTrendingVideos(String pageToken) {

        if (isLoading) return;

        isLoading = true;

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

                isLoading = false;

                if (response.isSuccessful() && response.body() != null) {

                    List<VideoItem> newVideos = response.body().getItems();

                    for (VideoItem video : newVideos) {
                        if (isValidVideo(video)) {
                            videoList.add(video);
                        }
                    }

                    adapter.notifyDataSetChanged();

                    nextPageToken = response.body().getNextPageToken();

                    if (nextPageToken == null) {
                        isLastPage = true;
                    }
                }
            }

            @Override
            public void onFailure(Call<YouTubeResponse> call, Throwable t) {
                isLoading = false;
            }
        });
    }
    private boolean isValidVideo(VideoItem video) {

        if (video == null) return false;

        // Check snippet
        if (video.getSnippet() == null) return false;

        if (video.getSnippet().getThumbnails() == null) return false;

        String thumbnailUrl = video.getSnippet()
                .getThumbnails()
                .getBestThumbnailUrl();

        if (thumbnailUrl == null || thumbnailUrl.isEmpty())
            return false;

        // Check statistics
        if (video.getStatistics() == null) return false;

        if (video.getStatistics().getViewCount() == null)
            return false;

        return true;
    }

}