package com.example.vote_app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CandidateAdapter extends RecyclerView.Adapter<CandidateAdapter.CandidateViewHolder> {

    private List<Candidate> candidateList;
    private Context context;
    private VoteManager voteManager;
    private int selectedPosition = -1;

    public CandidateAdapter(List<Candidate> candidateList, Context context, VoteManager voteManager) {
        this.candidateList = candidateList;
        this.context = context;
        this.voteManager = voteManager;
    }

    @NonNull
    @Override
    public CandidateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_candidate, parent, false);
        return new CandidateViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CandidateViewHolder holder, int position) {
        Candidate candidate = candidateList.get(position);

        holder.tvName.setText(candidate.getName());
        holder.tvBiography.setText(candidate.getBiography());
        holder.tvObjectives.setText(candidate.getObjectives());
        holder.tvProgram.setText(candidate.getProgram());

        // Vérifier si l'utilisateur a déjà voté pour cette élection
        String userEmail = ((HomeActivity) context).getUserEmail();
        boolean hasVoted = voteManager.hasUserVoted(candidate.getElectionType(), userEmail);

        holder.checkBoxVote.setEnabled(!hasVoted);

        if (hasVoted) {
            holder.checkBoxVote.setText("Already voted");
        } else {
            holder.checkBoxVote.setText("Vote for this candidate");
        }

        holder.checkBoxVote.setOnCheckedChangeListener(null);
        holder.checkBoxVote.setChecked(position == selectedPosition);

        holder.checkBoxVote.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    if (selectedPosition != holder.getAdapterPosition()) {
                        if (selectedPosition != -1) {
                            notifyItemChanged(selectedPosition);
                        }
                        selectedPosition = holder.getAdapterPosition();
                    }
                    showConfirmationDialog(candidate);
                } else {
                    if (selectedPosition == holder.getAdapterPosition()) {
                        selectedPosition = -1;
                    }
                }
            }
        });

    }

    private void showConfirmationDialog(Candidate candidate) {
        new AlertDialog.Builder(context)
                .setTitle("Vote confirmation")
                .setMessage("Are you sure you want to vote for " + candidate.getName() + "?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        processVote(candidate);
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        selectedPosition = -1;
                        notifyDataSetChanged();
                        dialog.dismiss();
                    }
                })
                .setCancelable(false)
                .show();
    }

    private void processVote(Candidate candidate) {
        String userEmail = ((HomeActivity) context).getUserEmail();

        // Sauvegarder le vote avec les détails du candidat
        voteManager.saveVote(candidate.getElectionType(), userEmail, candidate);

        // 🔥 INCRÉMENTER LE COMPTEUR DE VOTES POUR CE CANDIDAT
        voteManager.incrementCandidateVotes(candidate.getName(), candidate.getElectionType());

        // Désactiver tous les checkboxes
        notifyDataSetChanged();

        Toast.makeText(context, "Vote recorded for" + candidate.getName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public int getItemCount() {
        return candidateList.size();
    }

    static class CandidateViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvBiography, tvObjectives, tvProgram;
        CheckBox checkBoxVote;
        Button btnPlayVideo;

        public CandidateViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCandidateName);
            tvBiography = itemView.findViewById(R.id.tvBiography);
            tvObjectives = itemView.findViewById(R.id.tvObjectives);
            tvProgram = itemView.findViewById(R.id.tvProgram);
            checkBoxVote = itemView.findViewById(R.id.checkboxVote);

        }

    }


}