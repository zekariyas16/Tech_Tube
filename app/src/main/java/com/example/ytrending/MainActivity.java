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

import android.view.View;

import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.chip.ChipGroup;

import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import com.example.ytrending.network.GroqRetrofitClient;
import com.example.ytrending.network.GroqService;
import com.example.ytrending.model.GroqRequest;
import com.example.ytrending.model.GroqResponse;

public class MainActivity extends AppCompatActivity {

    private static final String API_KEY = "AIzaSyB9Gq4p4xa2Qz6P-eokasVPoPvpRMOvYvg";
    private static final String GROQ_API_KEY = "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";


    private RecyclerView recyclerView;
    private VideoAdapter adapter;
    private List<VideoItem> videoList = new ArrayList<>();
    private String nextPageToken = null;

    private boolean isLoading = false;
    private boolean isLastPage = false;
    private SwipeRefreshLayout swipeRefreshLayout;
    private String selectedTopicType = "programming";
    private ChipGroup chipGroup;
    private String currentQuery = null;

    private void setupSearch(SearchView searchView) {

        searchView.setQueryHint("Search tech videos...");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {

            @Override
            public boolean onQueryTextSubmit(String query) {

                if (query == null || query.trim().isEmpty())
                    return false;
                swipeRefreshLayout.setRefreshing(true);
                classifyWithGroq(query);

                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        setupSearch(searchView);

        return true;


    }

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

        Toolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);

        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {

            if (checkedId == View.NO_ID) return;

            if (checkedId == R.id.chipProgramming) {
                selectedTopicType = "programming";
            } else if (checkedId == R.id.chipAI) {
                selectedTopicType = "ai";
            } else if (checkedId == R.id.chipWeb) {
                selectedTopicType = "web";
            } else if (checkedId == R.id.chipAndroid) {
                selectedTopicType = "android";
            } else if (checkedId == R.id.chipData) {
                selectedTopicType = "data";
            } else if (checkedId == R.id.chipSecurity) {
                selectedTopicType = "security";
            } else if (checkedId == R.id.chipDevOps) {
                selectedTopicType = "devops";
            } else if (checkedId == R.id.chipCloud) {
                selectedTopicType = "cloud";
            }

            Log.d("CHIP_DEBUG", "Selected: " + selectedTopicType);
            currentQuery = null;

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

    private void classifyWithGroq(String query) {

        GroqService service = GroqRetrofitClient
                .getClient()
                .create(GroqService.class);

        GroqRequest request = new GroqRequest(query);

        Call<GroqResponse> call =
                service.classifyQuery("Bearer " + GROQ_API_KEY, request);

        call.enqueue(new retrofit2.Callback<GroqResponse>() {
            @Override
            public void onResponse(Call<GroqResponse> call,
                                   Response<GroqResponse> response) {


                if (!response.isSuccessful()) {
                    try {
                        String error = response.errorBody() != null
                                ? response.errorBody().string()
                                : "No error body";
                    } catch (Exception e) {
                    }

                    showInvalidSearchMessage();
                    return;
                }

                if (response.body() == null) {
                    showInvalidSearchMessage();
                    return;
                }

                String answer = response.body()
                        .getChoices()
                        .get(0)
                        .getMessage()
                        .getContent();

                String cleanAnswer = answer.trim().toLowerCase();

                if (cleanAnswer.contains("yes")) {
                    proceedWithSearch(query);
                } else {
                    showInvalidSearchMessage();
                }
            }

            @Override
            public void onFailure(Call<GroqResponse> call, Throwable t) {
                showInvalidSearchMessage();
            }
        });
    }

    private void proceedWithSearch(String query) {
        swipeRefreshLayout.setRefreshing(false);
        currentQuery = query;

        isLoading = false;
        isLastPage = false;
        nextPageToken = null;

        videoList.clear();
        adapter.notifyDataSetChanged();

        fetchEducationVideos(null);
    }

    private void showInvalidSearchMessage() {
        swipeRefreshLayout.setRefreshing(false);
        runOnUiThread(() ->
                android.widget.Toast.makeText(
                        MainActivity.this,
                        "Only technology-related searches are allowed.",
                        android.widget.Toast.LENGTH_LONG
                ).show()
        );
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
                (currentQuery != null && !currentQuery.isEmpty())
                        ? currentQuery
                        : getTechQueryByType(selectedTopicType),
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
                        "machine learning tutorial",
                        "deep learning explained",
                        "neural networks basics",
                        "AI projects tutorial"
                };
                break;

            case "web":
                topics = new String[]{
                        "react js tutorial",
                        "frontend development tutorial",
                        "backend development nodejs",
                        "full stack development"
                };
                break;

            case "android":
                topics = new String[]{
                        "android development tutorial",
                        "kotlin android tutorial",
                        "jetpack compose tutorial"
                };
                break;

            case "data":
                topics = new String[]{
                        "data science tutorial",
                        "python pandas tutorial",
                        "data analysis project"
                };
                break;

            case "security":
                topics = new String[]{
                        "cybersecurity basics",
                        "ethical hacking tutorial",
                        "network security tutorial"
                };
                break;

            case "devops":
                topics = new String[]{
                        "devops tutorial",
                        "docker tutorial",
                        "kubernetes basics"
                };
                break;

            case "cloud":
                topics = new String[]{
                        "aws tutorial",
                        "azure tutorial",
                        "cloud computing basics"
                };
                break;

            default:
                topics = new String[]{
                        "java programming tutorial",
                        "data structures and algorithms",
                        "software engineering lecture"
                };
        }

        int randomIndex = (int) (Math.random() * topics.length);
        return topics[randomIndex];
    }
}