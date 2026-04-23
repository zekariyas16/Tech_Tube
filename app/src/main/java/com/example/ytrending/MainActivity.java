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
import java.util.Locale;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.chip.Chip;

public class MainActivity extends AppCompatActivity {

    private static final String API_KEY = "AIzaSyB9Gq4p4xa2Qz6P-eokasVPoPvpRMOvYvg";

    private RecyclerView recyclerView;
    private VideoAdapter adapter;
    private List<VideoItem> videoList = new ArrayList<>();
    private String nextPageToken = null;

    private boolean isLoading = false;
    private boolean isLastPage = false;
    private SwipeRefreshLayout swipeRefreshLayout;
    private String selectedTopicType = "programming";
    private ChipGroup chipGroup;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        swipeRefreshLayout = findViewById(R.id.swipeRefresh);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new VideoAdapter(this, videoList);
        recyclerView.setAdapter(adapter);
        chipGroup = findViewById(R.id.chipGroup);

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {

            if (checkedIds.isEmpty()) return;

            int selectedId = checkedIds.get(0);

            if (selectedId == R.id.chipProgramming) {
                selectedTopicType = "programming";
            } else if (selectedId == R.id.chipAI) {
                selectedTopicType = "ai";
            } else if (selectedId == R.id.chipWeb) {
                selectedTopicType = "web";
            } else if (selectedId == R.id.chipAndroid) {
                selectedTopicType = "android";
            }

            // Reset list
            Log.d("CHIP_DEBUG", "Selected: " + selectedTopicType);
            resetAndReload();
        });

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

                        fetchEducationVideos(nextPageToken);
                    }
                }
            }
        });
        swipeRefreshLayout.setOnRefreshListener(() -> {

            // Reset everything
            videoList.clear();
            adapter.notifyDataSetChanged();

            nextPageToken = null;
            isLastPage = false;

            fetchEducationVideos(null);
        });

        fetchEducationVideos(null);
    }

    private void resetAndReload() {

        swipeRefreshLayout.setRefreshing(false);

        isLoading = false;
        isLastPage = false;
        nextPageToken = null;

        videoList.clear();
        adapter.notifyDataSetChanged();

        fetchEducationVideos(null);
    }
/*private void fetchTrendingVideos(String pageToken) {

        if (isLoading) return;

        isLoading = true;

        YouTubeService service = RetrofitClient
                .getClient()
                .create(YouTubeService.class);

        Call<YouTubeResponse> call = service.fetchEducationVideos(
                "snippet,statistics",
                "mostPopular",
                selectedCountryCode,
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
                        videoList.addAll(response.body().getItems());
                        adapter.notifyDataSetChanged();
                    }

                    adapter.notifyDataSetChanged();

                    nextPageToken = response.body().getNextPageToken();

                    if (nextPageToken == null) {
                        isLastPage = true;
                    }
                }
                swipeRefreshLayout.setRefreshing(false);
            }

            @Override
            public void onFailure(Call<YouTubeResponse> call, Throwable t) {
                isLoading = false;
                swipeRefreshLayout.setRefreshing(false);
            }
        });
    }*/
  /*  private boolean isValidVideo(VideoItem video) {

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
    }*/

    private void fetchEducationVideos(String pageToken) {
        Log.d("FETCH_CALLED", "Fetching with topic: " + selectedTopicType);
        if (isLoading && pageToken != null) return;

        isLoading = true;

        YouTubeService service = RetrofitClient
                .getClient()
                .create(YouTubeService.class);

        Call<YouTubeResponse> call = service.searchVideos(
                "snippet",
                getTechQueryByType(selectedTopicType),
                "video",
                10,
                pageToken,
                API_KEY
        );

        call.enqueue(new Callback<YouTubeResponse>() {
            @Override
            public void onResponse(Call<YouTubeResponse> call, Response<YouTubeResponse> response) {

                isLoading = false;

                if (response.isSuccessful() && response.body() != null) {

                    List<VideoItem> items = response.body().getItems();

                    Log.d("SEARCH_DEBUG", "Items size: " + items.size());

                    videoList.addAll(items);
                    adapter.notifyDataSetChanged();

                    nextPageToken = response.body().getNextPageToken();
                }

                swipeRefreshLayout.setRefreshing(false);
            }

            @Override
            public void onFailure(Call<YouTubeResponse> call, Throwable t) {
                isLoading = false;
                swipeRefreshLayout.setRefreshing(false);
                Log.e("SEARCH_ERROR", t.getMessage());
            }
        });
    }
    private String getTechQueryByType(String type) {

        String[] topics;

        switch (type) {

            case "ai":
                topics = new String[]{
                        "machine learning explained",
                        "artificial intelligence tutorial",
                        "deep learning basics",
                        "neural networks explained",
                        "AI for beginners"
                };
                break;

            case "web":
                topics = new String[]{
                        "web development tutorial",
                        "react js tutorial",
                        "frontend development basics",
                        "backend development nodejs",
                        "full stack web development"
                };
                break;

            case "android":
                topics = new String[]{
                        "android development tutorial",
                        "android studio tutorial",
                        "kotlin android app",
                        "build android app step by step",
                        "jetpack compose tutorial"
                };
                break;

            default: // programming
                topics = new String[]{
                        "java programming tutorial",
                        "data structures and algorithms",
                        "software engineering lecture",
                        "computer science tutorial",
                        "python programming tutorial"
                };
        }

        int randomIndex = (int) (Math.random() * topics.length);
        return topics[randomIndex];
    }
}