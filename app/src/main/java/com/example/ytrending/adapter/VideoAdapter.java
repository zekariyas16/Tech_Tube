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

            holder.tvViews.setText("Views: " +
                    video.getStatistics().getViewCount());
        } else {
            holder.tvViews.setText("Views: Not available");
        }
    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }

    public static class VideoViewHolder extends RecyclerView.ViewHolder {

        ImageView imgThumbnail;
        TextView tvTitle, tvChannel, tvViews;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);

            imgThumbnail = itemView.findViewById(R.id.imgThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvChannel = itemView.findViewById(R.id.tvChannel);
            tvViews = itemView.findViewById(R.id.tvViews);
        }
    }
}