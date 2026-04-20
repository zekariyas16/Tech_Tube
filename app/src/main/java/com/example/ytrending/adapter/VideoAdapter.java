package com.example.ytrending.adapter;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ytrending.R;
import com.example.ytrending.model.VideoItem;

import java.util.List;
import android.content.Intent;
import android.net.Uri;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import android.widget.ImageView;
public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private Context context;
    private List<VideoItem> videoList;

    public VideoAdapter(Context context, List<VideoItem> videoList) {
        this.context = context;
        this.videoList = videoList;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    private String formatViews(String viewCountStr) {

        try {
            long views = Long.parseLong(viewCountStr);

            if (views >= 1_000_000_000) {
                return String.format("%.1fB", views / 1_000_000_000.0);
            } else if (views >= 1_000_000) {
                return String.format("%.1fM", views / 1_000_000.0);
            } else if (views >= 1_000) {
                return String.format("%.1fK", views / 1_000.0);
            } else {
                return String.valueOf(views);
            }

        } catch (Exception e) {
            return viewCountStr; // fallback
        }
    }

    private String getTimeAgo(String publishedAt) {

        try {
            SimpleDateFormat sdf =
                    new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

            Date videoDate = sdf.parse(publishedAt);
            long videoTime = videoDate.getTime();
            long currentTime = System.currentTimeMillis();

            long diff = currentTime - videoTime;

            long seconds = diff / 1000;
            long minutes = seconds / 60;
            long hours = minutes / 60;
            long days = hours / 24;

            if (days > 365) {
                return (days / 365) + " years ago";
            } else if (days > 30) {
                return (days / 30) + " months ago";
            } else if (days > 7) {
                return (days / 7) + " weeks ago";
            } else if (days > 0) {
                return days + " days ago";
            } else if (hours > 0) {
                return hours + " hours ago";
            } else if (minutes > 0) {
                return minutes + " minutes ago";
            } else {
                return "Just now";
            }

        } catch (ParseException e) {
            return "";
        }
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {

        VideoItem video = videoList.get(position);


        if (video.getSnippet() != null) {

            holder.tvTitle.setText(video.getSnippet().getTitle());
            holder.tvChannel.setText(video.getSnippet().getChannelTitle());

            if (video.getSnippet().getThumbnails() != null) {

                String imageUrl = video.getSnippet()
                        .getThumbnails()
                        .getBestThumbnailUrl();

                if (imageUrl != null) {
                    Glide.with(context)
                            .load(imageUrl)
                            .placeholder(R.drawable.ic_launcher_background) // temporary placeholder
                            .into(holder.imgThumbnail);
                }
            }
        }

        if (video.getStatistics() != null &&
                video.getStatistics().getViewCount() != null) {

            String rawViews = video.getStatistics().getViewCount();
            String formattedViews = formatViews(rawViews);

            holder.tvViews.setText("Views: " + formattedViews);

        } else {
            holder.tvViews.setText("Views: Not available");
        }

        holder.itemView.setOnClickListener(v -> {

            String videoId = video.getId();

            if (videoId == null) return;

            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("vnd.youtube:" + videoId));

            intent.setPackage("com.google.android.youtube");

            try {
                context.startActivity(intent);
            } catch (Exception e) {

                // If YouTube app not installed, open in browser
                Intent webIntent = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.youtube.com/watch?v=" + videoId));

                context.startActivity(webIntent);
            }
        });

        if (video.getSnippet() != null &&
                video.getSnippet().getPublishedAt() != null) {

            String timeAgo = getTimeAgo(video.getSnippet().getPublishedAt());
            holder.tvPublished.setText(timeAgo);
        }



        holder.imgDownload.setOnClickListener(v -> {

            String videoId = video.getId();
            if (videoId == null) return;

            String url = "https://www.sosyoutube.com/watch?v=" + videoId;

            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            context.startActivity(browserIntent);
        });
    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }

    public static class VideoViewHolder extends RecyclerView.ViewHolder {

        ImageView imgThumbnail;
        TextView tvTitle, tvChannel, tvViews;
        TextView tvPublished;
        ImageView imgDownload;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);

            imgThumbnail = itemView.findViewById(R.id.imgThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvChannel = itemView.findViewById(R.id.tvChannel);
            tvViews = itemView.findViewById(R.id.tvViews);
            tvPublished = itemView.findViewById(R.id.tvPublished);
            imgDownload = itemView.findViewById(R.id.imgDownload);
        }
    }
}