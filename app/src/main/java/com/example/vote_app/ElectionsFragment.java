package com.example.vote_app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ElectionsFragment extends Fragment {

    private Spinner spinner;
    private RecyclerView recyclerView;
    private CandidateAdapter candidateAdapter;
    private List<Candidate> candidateList;
    private VoteManager voteManager;

    public ElectionsFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_elections, container, false);

        // Initialisation du VoteManager
        voteManager = new VoteManager(getActivity());

        // Initialisation du Spinner
        spinner = view.findViewById(R.id.spinnerElectionTypes);
        recyclerView = view.findViewById(R.id.recyclerViewCandidates);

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
        candidateList = new ArrayList<>();
        candidateAdapter = new CandidateAdapter(candidateList, getActivity(), voteManager);
        recyclerView.setAdapter(candidateAdapter);

        // Gestion du changement de sélection du spinner
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedElection = electionTypes[position];
                loadCandidatesForElection(selectedElection);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                candidateList.clear();
                candidateAdapter.notifyDataSetChanged();
            }
        });

        return view;
    }

    private void loadCandidatesForElection(String electionType) {
        candidateList.clear();

        switch (electionType) {
            case "Presidential":
                candidateList.add(new Candidate(
                        "Kaïs Saïed",
                        "Former governor with 5 years of experience",
                        "Economic and educational reform",
                        "Detailed program for the economy...",
                        electionType
                ));

                candidateList.add(new Candidate(
                        "Beji Caïd Essebsi",
                        "Lawyer and statesman",
                        "Build and preserve an independent, modern and democratic Tunisian state",
                        "State stability and national security",
                        electionType
                ));
                break;

            case "Legislative":
                candidateList.add(new Candidate(
                        "Ahmed Ben Salah",
                        "Lawyer specializing in constitutional law",
                        "Transparency and anti-corruption reform",
                        "Complete legislative program for justice reform...",
                        electionType
                        
                ));

                candidateList.add(new Candidate(
                        "Fatima Mansouri",
                        "Former minister with 8 years experience",
                        "Women rights and social equality",
                        "Social justice and equality program...",
                        electionType
                ));
                break;

            case "Municipal":
                candidateList.add(new Candidate(
                        "Mouhamed Ali",
                        "10 years of experience in urban finance",
                        "Urban development and infrastructure",
                        "Complete municipal development program...",
                        electionType
                ));

                candidateList.add(new Candidate(
                        "Leila Trabelsi",
                        "Urban planner and environmental specialist",
                        "Sustainable development and green spaces",
                        "Environmental protection and urban planning...",
                        electionType
                ));
                break;

            case "Union":
                candidateList.add(new Candidate(
                        "Samir Chennoufi",
                        "Trade union leader with 15 years experience",
                        "Workers rights and fair wages",
                        "Labor rights and social protection program...",
                        electionType
                ));

                candidateList.add(new Candidate(
                        "Nadia Boussetta",
                        "Labor rights activist",
                        "Gender equality in workplace",
                        "Women empowerment and equal opportunities...",
                        electionType
                ));
                break;
        }

        candidateAdapter.notifyDataSetChanged();
    }
}