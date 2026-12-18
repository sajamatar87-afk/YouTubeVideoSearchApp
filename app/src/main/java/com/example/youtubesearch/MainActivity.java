package com.example.youtubesearch;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.youtubesearch.model.SearchResponse;
import com.example.youtubesearch.model.VideoItem;

import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private EditText searchInput;
    private Button searchButton;
    private ProgressBar progressBar;
    private TextView statusText;
    private VideoAdapter adapter;
    private Call<SearchResponse> activeCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchInput = findViewById(R.id.searchInput);
        searchButton = findViewById(R.id.searchButton);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        adapter = new VideoAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        searchButton.setOnClickListener(view -> searchVideos());
        searchInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    actionId == EditorInfo.IME_ACTION_DONE) {
                searchVideos();
                return true;
            }
            return false;
        });

        statusText.setText("Enter a keyword to start searching.");
    }

    private void searchVideos() {
        String query = searchInput.getText().toString().trim();

        if (query.isEmpty()) {
            searchInput.setError("Please enter a search term");
            searchInput.requestFocus();
            return;
        }

        if (ApiConfig.API_KEY.equals("YOUR_API_KEY_HERE") ||
                ApiConfig.API_KEY.trim().isEmpty()) {
            showError("Add your YouTube API key in ApiConfig.java.");
            return;
        }

        if (activeCall != null) activeCall.cancel();

        setLoading(true);
        statusText.setText("");
        adapter.submitList(null);

        activeCall = ApiClient.getService().searchVideos(
                "snippet", "video", query, ApiConfig.MAX_RESULTS, ApiConfig.API_KEY
        );

        activeCall.enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                setLoading(false);

                if (!response.isSuccessful()) {
                    if (response.code() == 403) {
                        showError("API access denied. Check the API key, quota, and API activation.");
                    } else {
                        showError("Request failed. HTTP code: " + response.code());
                    }
                    return;
                }

                SearchResponse body = response.body();
                List<VideoItem> items = body == null ? null : body.getItems();

                if (items == null || items.isEmpty()) {
                    statusText.setText("No videos found. Try another keyword.");
                    return;
                }

                adapter.submitList(items);
                statusText.setText(items.size() + " videos found.");
            }

            @Override
            public void onFailure(Call<SearchResponse> call, Throwable error) {
                if (call.isCanceled()) return;
                setLoading(false);

                if (error instanceof IOException) {
                    showError("Network error. Check your internet connection.");
                } else {
                    showError("Unable to complete the search. Please try again.");
                }
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? ProgressBar.VISIBLE : ProgressBar.GONE);
        searchButton.setEnabled(!loading);
        searchButton.setText(loading ? "Searching..." : "Search");
    }

    private void showError(String message) {
        setLoading(false);
        statusText.setText(message);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        if (activeCall != null) activeCall.cancel();
        super.onDestroy();
    }
}
