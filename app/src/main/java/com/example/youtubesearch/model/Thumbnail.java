package com.example.youtubesearch.model;

import com.google.gson.annotations.SerializedName;

public class Thumbnail {
    @SerializedName("url")
    private String url;

    public String getUrl() { return url; }
}
