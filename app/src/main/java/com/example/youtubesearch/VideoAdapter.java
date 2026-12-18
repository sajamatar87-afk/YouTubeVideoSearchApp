package com.example.youtubesearch;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.youtubesearch.model.Thumbnail;
import com.example.youtubesearch.model.VideoItem;
import com.example.youtubesearch.model.VideoSnippet;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoHolder> {
    private final List<VideoItem> videos = new ArrayList<>();

    public void submitList(List<VideoItem> items) {
        videos.clear();
        if (items != null) videos.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VideoHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoHolder holder, int position) {
        VideoItem item = videos.get(position);
        VideoSnippet snippet = item.getSnippet();
        if (snippet == null) return;

        holder.title.setText(orDefault(snippet.getTitle(), "Untitled video"));
        holder.description.setText(orDefault(snippet.getDescription(), "No description available."));
        holder.channel.setText("Channel: " + orDefault(snippet.getChannelTitle(), "Unknown"));
        holder.date.setText("Published: " + orDefault(snippet.getPublishedAt(), "Unknown"));

        String imageUrl = null;
        if (snippet.getThumbnails() != null) {
            Thumbnail thumbnail = snippet.getThumbnails().getBestAvailable();
            if (thumbnail != null) imageUrl = thumbnail.getUrl();
        }

        Glide.with(holder.thumbnail)
                .load(imageUrl)
                .placeholder(R.drawable.thumbnail_placeholder)
                .error(R.drawable.thumbnail_placeholder)
                .centerCrop()
                .into(holder.thumbnail);

        holder.itemView.setOnClickListener(v -> openVideo(v.getContext(), item));
    }

    private void openVideo(Context context, VideoItem item) {
        String videoId = extractVideoId(item);
        if (videoId == null || videoId.trim().isEmpty()) {
            Toast.makeText(context, "رابط الفيديو غير متوفر", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri watchUri = Uri.parse("https://www.youtube.com/watch?v=" + videoId.trim());
        Intent intent = new Intent(Intent.ACTION_VIEW, watchUri);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "تعذر فتح الفيديو", Toast.LENGTH_SHORT).show();
        }
    }

    private String extractVideoId(VideoItem item) {
        if (item == null) return null;

        // 1) جرّب getVideoId() مباشرة إذا كانت موجودة في VideoItem
        try {
            Method m = item.getClass().getMethod("getVideoId");
            Object val = m.invoke(item);
            if (val instanceof String && !((String) val).isEmpty()) {
                return (String) val;
            }
        } catch (Exception ignored) {
        }

        // 2) جرّب getId().getVideoId() حسب بنية استجابة YouTube Data API
        try {
            Method getIdMethod = item.getClass().getMethod("getId");
            Object idObj = getIdMethod.invoke(item);
            if (idObj != null) {
                Method getVideoIdMethod = idObj.getClass().getMethod("getVideoId");
                Object val = getVideoIdMethod.invoke(idObj);
                if (val instanceof String && !((String) val).isEmpty()) {
                    return (String) val;
                }
            }
        } catch (Exception ignored) {
        }

        return null;
    }

    private String orDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    static class VideoHolder extends RecyclerView.ViewHolder {
        final ImageView thumbnail;
        final TextView title, description, channel, date;

        VideoHolder(@NonNull View itemView) {
            super(itemView);
            thumbnail = itemView.findViewById(R.id.videoThumbnail);
            title = itemView.findViewById(R.id.videoTitle);
            description = itemView.findViewById(R.id.videoDescription);
            channel = itemView.findViewById(R.id.channelTitle);
            date = itemView.findViewById(R.id.publishedAt);
        }
    }
}