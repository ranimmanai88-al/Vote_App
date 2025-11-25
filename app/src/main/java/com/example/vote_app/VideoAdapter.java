package com.example.vote_app;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.VideoView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private VideoItem[] videoItems;

    public VideoAdapter(VideoItem[] videoItems) {
        this.videoItems = videoItems;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        holder.bind(videoItems[position]);
    }

    @Override
    public int getItemCount() {
        return videoItems.length;
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {
        private VideoView videoView;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            videoView = itemView.findViewById(R.id.videoView);
        }

        public void bind(VideoItem videoItem) {
            try {
                Uri videoUri = Uri.parse("android.resource://" +
                        itemView.getContext().getPackageName() + "/" + videoItem.getVideoResource());

                videoView.setVideoURI(videoUri);
                videoView.setOnPreparedListener(mp -> {
                    mp.setLooping(true);
                    videoView.start();
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}