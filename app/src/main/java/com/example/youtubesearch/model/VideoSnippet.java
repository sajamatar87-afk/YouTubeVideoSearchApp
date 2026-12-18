package com.example.youtubesearch.model;

import com.google.gson.annotations.SerializedName;

public class VideoSnippet {
    @SerializedName("title") private String title;
    @SerializedName("description") private String description;
    @SerializedName("publishedAt") private String publishedAt;
    @SerializedName("channelTitle") private String channelTitle;
    @SerializedName("thumbnails") private Thumbnails thumbnails;

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPublishedAt() { return publishedAt; }
    public String getChannelTitle() { return channelTitle; }
    public Thumbnails getThumbnails() { return thumbnails; }
}
