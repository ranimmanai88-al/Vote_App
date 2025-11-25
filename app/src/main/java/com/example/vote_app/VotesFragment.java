package com.example.vote_app;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

public class VotesFragment extends Fragment {

    private TextView tvVoteStatus, tvCandidateName, tvElectionType, tvBiography, tvObjectives, tvProgram;
    private ViewGroup voteDetailsLayout;
    private VoteManager voteManager;

    public VotesFragment() {
        // Required empty public constructor
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_votes, container, false);

        // Initialisation des vues
        tvVoteStatus = view.findViewById(R.id.tvVoteStatus);
        tvCandidateName = view.findViewById(R.id.tvCandidateName);
        tvElectionType = view.findViewById(R.id.tvElectionType);
        tvBiography = view.findViewById(R.id.tvBiography);
        tvObjectives = view.findViewById(R.id.tvObjectives);
        tvProgram = view.findViewById(R.id.tvProgram);
        voteDetailsLayout = view.findViewById(R.id.voteDetailsLayout);

        // Initialisation du VoteManager
        voteManager = new VoteManager(getActivity());

        // Charger les informations de vote de l'utilisateur
        loadUserVoteInfo();

        return view;
    }

    private void loadUserVoteInfo() {
        String userEmail = ((HomeActivity) getActivity()).getUserEmail();

        // Obtenir le type d'élection pour lequel l'utilisateur a voté
        String votedElectionType = voteManager.getUserVotedElectionType(userEmail);

        if (votedElectionType != null) {
            // L'utilisateur a voté, afficher les détails
            Candidate votedCandidate = voteManager.getVotedCandidate(votedElectionType, userEmail);

            if (votedCandidate != null) {
                displayVoteDetails(votedCandidate, votedElectionType);
            } else {
                showNoVote();
            }
        } else {
            // L'utilisateur n'a pas encore voté
            showNoVote();
        }
    }

    private void displayVoteDetails(Candidate candidate, String electionType) {
        // Afficher le statut
        tvVoteStatus.setText("You voted for:");
        tvVoteStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

        // Afficher les détails du candidat
        tvCandidateName.setText(candidate.getName());
        tvElectionType.setText("Election : " + electionType);
        tvBiography.setText("Biographie : " + candidate.getBiography());
        tvObjectives.setText("Goals : " + candidate.getObjectives());
        tvProgram.setText("Program : " + candidate.getProgram());

        // Montrer la section des détails
        voteDetailsLayout.setVisibility(View.VISIBLE);
    }

    private void showNoVote() {
        tvVoteStatus.setText("You have not yet voted");
        tvVoteStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        voteDetailsLayout.setVisibility(View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Recharger les informations quand le fragment redevient visible
        loadUserVoteInfo();
    }
}