package com.example.youtubesearch.model;

import com.google.gson.annotations.SerializedName;

public class VideoItem {
    @SerializedName("id")
    private VideoId id;

    @SerializedName("snippet")
    private VideoSnippet snippet;

    public VideoId getId() { return id; }
    public VideoSnippet getSnippet() { return snippet; }
}
