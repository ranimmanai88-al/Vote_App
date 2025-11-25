package com.example.vote_app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ResultsFragment extends Fragment {

    private Spinner spinner;
    private RecyclerView recyclerView;
    private ResultsAdapter resultsAdapter;
    private List<ResultItem> resultList;
    private VoteManager voteManager;
    private TextView tvTotalVotes, tvNoResults;

    public ResultsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_results, container, false);

        // Initialisation
        voteManager = new VoteManager(getActivity());
        spinner = view.findViewById(R.id.spinnerResults);
        recyclerView = view.findViewById(R.id.recyclerViewResults);
        tvTotalVotes = view.findViewById(R.id.tvTotalVotes);
        tvNoResults = view.findViewById(R.id.tvNoResults);

        // Setup Spinner
        String[] electionTypes = {"Presidential", "Legislative", "Municipal", "Union"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                getActivity(),
                android.R.layout.simple_spinner_item,
                electionTypes
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        resultList = new ArrayList<>();
        resultsAdapter = new ResultsAdapter(resultList);
        recyclerView.setAdapter(resultsAdapter);

        // Gestion du changement de sélection du spinner
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedElection = electionTypes[position];
                loadResultsForElection(selectedElection);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                showNoResults();
            }
        });

        return view;
    }

    private void loadResultsForElection(String electionType) {
        resultList.clear();

        // Obtenir le total des votes pour cette élection
        int totalVotes = voteManager.getTotalVotes(electionType);

        if (totalVotes == 0) {
            showNoResults();
            return;
        }

        // Afficher le total des votes
        tvTotalVotes.setText("Total votes : " + totalVotes);
        tvTotalVotes.setVisibility(View.VISIBLE);

        // Obtenir tous les candidats pour cette élection
        Set<String> candidates = voteManager.getAllCandidates(electionType);

        for (String candidateName : candidates) {
            int voteCount = voteManager.getCandidateVotes(candidateName, electionType);

            // ⚠️ CORRECTION ICI - CALCUL CORRECT DU POURCENTAGE ⚠️
            float percentageFloat = 0;
            if (totalVotes > 0) {
                percentageFloat = ((float) voteCount / totalVotes) * 100;
            }
            int percentage = Math.round(percentageFloat); // Arrondi à l'entier le plus proche

            ResultItem resultItem = new ResultItem(candidateName, voteCount, percentage, electionType);
            resultList.add(resultItem);
        }

        // Trier par nombre de votes (décroissant)
        resultList.sort((o1, o2) -> Integer.compare(o2.getVoteCount(), o1.getVoteCount()));

        resultsAdapter.notifyDataSetChanged();
        recyclerView.setVisibility(View.VISIBLE);
        tvNoResults.setVisibility(View.GONE);
    }

    private void showNoResults() {
        tvTotalVotes.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
        tvNoResults.setVisibility(View.VISIBLE);
        tvNoResults.setText("No votes have been cast in this election yet.");
    }

}