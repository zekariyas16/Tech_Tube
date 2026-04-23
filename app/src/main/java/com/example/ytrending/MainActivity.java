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

public class MainActivity extends AppCompatActivity {

    private static final String API_KEY = "AIzaSyB9Gq4p4xa2Qz6P-eokasVPoPvpRMOvYvg";

    private RecyclerView recyclerView;
    private VideoAdapter adapter;
    private List<VideoItem> videoList = new ArrayList<>();
    private String nextPageToken = null;

    private boolean isLoading = false;
    private boolean isLastPage = false;
    private Spinner spinnerCountry;
    private String selectedCountryCode = "US";
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("COUNTRY_CODE", getUserCountryCode());
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        spinnerCountry = findViewById(R.id.spinnerCountry);
        swipeRefreshLayout = findViewById(R.id.swipeRefresh);

        final String[] countryNames = {
                "United States",
                "Ethiopia",
                "India",
                "United Kingdom",
                "Nigeria",
                "Morocco",
                "Japan",
                "South Korea"
        };

        final String[] countryCodes = {
                "US",
                "ET",
                "IN",
                "GB",
                "NG",
                "MA",
                "JP",
                "KR"
        };

        ArrayAdapter<String> adapterSpinner =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_dropdown_item,
                        countryNames);

        spinnerCountry.setAdapter(adapterSpinner);
        spinnerCountry.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                selectedCountryCode = countryCodes[position];

                // Reset list
                videoList.clear();
                adapter.notifyDataSetChanged();

                nextPageToken = null;
                isLastPage = false;

                fetchEducationVideos(null);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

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
    private String getUserCountryCode() {

        String countryCode = Locale.getDefault().getCountry();

        if (countryCode == null || countryCode.isEmpty()) {
            return "US"; // fallback
        }

        return countryCode;
    }
    private void fetchEducationVideos(String pageToken) {

        if (isLoading) return;

        isLoading = true;

        YouTubeService service = RetrofitClient
                .getClient()
                .create(YouTubeService.class);

        Call<YouTubeResponse> call = service.searchVideos(
                "snippet",
                getTechQuery(),
                "video",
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
    private String getTechQuery() {

        String[] techTopics = {
                "computer science tutorial",
                "java programming tutorial",
                "android development",
                "machine learning explained",
                "data structures and algorithms",
                "software engineering lecture",
                "cybersecurity basics",
                "artificial intelligence explained",
                "web development tutorial",
                "cloud computing tutorial"
        };

        int randomIndex = (int) (Math.random() * techTopics.length);

        return techTopics[randomIndex];
    }
}