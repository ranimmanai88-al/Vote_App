package com.example.vote_app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ResultsAdapter extends RecyclerView.Adapter<ResultsAdapter.ResultViewHolder> {

    private List<ResultItem> resultList;

    public ResultsAdapter(List<ResultItem> resultList) {
        this.resultList = resultList;
    }

    @NonNull
    @Override
    public ResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_result, parent, false);
        return new ResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultViewHolder holder, int position) {
        ResultItem resultItem = resultList.get(position);

        holder.tvCandidateName.setText(resultItem.getCandidateName());
        holder.tvVoteCount.setText(resultItem.getVoteCount() + " votes");
        holder.tvPercentage.setText(resultItem.getPercentage() + "%");

        // Mettre à jour la progress bar
        holder.progressBar.setProgress(resultItem.getPercentage());

        // Changer la couleur en fonction de la position (or, argent, bronze)
        if (position == 0) {
            holder.progressBar.setProgressTintList(holder.itemView.getContext().getColorStateList(android.R.color.holo_orange_dark));
        } else if (position == 1) {
            holder.progressBar.setProgressTintList(holder.itemView.getContext().getColorStateList(android.R.color.darker_gray));
        } else if (position == 2) {
            holder.progressBar.setProgressTintList(holder.itemView.getContext().getColorStateList(android.R.color.holo_orange_light));
        } else {
            holder.progressBar.setProgressTintList(holder.itemView.getContext().getColorStateList(android.R.color.holo_blue_dark));
        }
    }

    @Override
    public int getItemCount() {
        return resultList.size();
    }

    static class ResultViewHolder extends RecyclerView.ViewHolder {
        TextView tvCandidateName, tvVoteCount, tvPercentage;
        ProgressBar progressBar;

        public ResultViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCandidateName = itemView.findViewById(R.id.tvCandidateName);
            tvVoteCount = itemView.findViewById(R.id.tvVoteCount);
            tvPercentage = itemView.findViewById(R.id.tvPercentage);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}