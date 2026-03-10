package com.example.mediaplayerapp;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AudioAdapter extends RecyclerView.Adapter<AudioAdapter.AudioViewHolder> {

    private List<AudioFile> audioFiles;
    private OnAudioClickListener listener;
    private int currentlyPlayingPosition = -1;

    public interface OnAudioClickListener {
        void onAudioClick(int position);
    }

    public AudioAdapter(List<AudioFile> audioFiles, OnAudioClickListener listener) {
        this.audioFiles = audioFiles;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AudioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_audio, parent, false);
        return new AudioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AudioViewHolder holder, int position) {
        AudioFile audioFile = audioFiles.get(position);
        holder.tvTitle.setText(audioFile.getTitle());
        holder.tvArtist.setText(audioFile.getArtist());
        holder.tvDuration.setText(audioFile.getFormattedDuration());
        
        if (position == currentlyPlayingPosition) {
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E3F2FD"));
        } else {
            holder.cardView.setCardBackgroundColor(Color.WHITE);
        }
        
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onAudioClick(holder.getAdapterPosition());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return audioFiles.size();
    }

    public void setCurrentlyPlaying(int position) {
        int previousPosition = currentlyPlayingPosition;
        currentlyPlayingPosition = position;
        notifyItemChanged(previousPosition);
        notifyItemChanged(currentlyPlayingPosition);
    }

    static class AudioViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvTitle, tvArtist, tvDuration;

        public AudioViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvArtist = itemView.findViewById(R.id.tvArtist);
            tvDuration = itemView.findViewById(R.id.tvDuration);
        }
    }
}
