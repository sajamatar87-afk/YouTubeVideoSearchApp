package com.example.youtubesearch.model;

import com.google.gson.annotations.SerializedName;

public class Thumbnails {
    @SerializedName("high") private Thumbnail high;
    @SerializedName("medium") private Thumbnail medium;
    @SerializedName("default") private Thumbnail defaultThumbnail;

    public Thumbnail getBestAvailable() {
        if (high != null && high.getUrl() != null) return high;
        if (medium != null && medium.getUrl() != null) return medium;
        return defaultThumbnail;
    }
}
