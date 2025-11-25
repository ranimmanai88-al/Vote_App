package com.example.vote_app;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class VoteManager {
    private static final String PREF_NAME = "VotePrefs";
    private static final String KEY_VOTED_ELECTIONS = "voted_elections";

    // Clés pour stocker les détails du candidat
    private static final String KEY_CANDIDATE_NAME = "candidate_name_";
    private static final String KEY_CANDIDATE_BIO = "candidate_bio_";
    private static final String KEY_CANDIDATE_OBJECTIVES = "candidate_objectives_";
    private static final String KEY_CANDIDATE_PROGRAM = "candidate_program_";
    private static final String KEY_CANDIDATE_ELECTION_TYPE = "candidate_election_type_";

    private SharedPreferences sharedPreferences;

    public VoteManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean hasUserVoted(String electionType, String userEmail) {
        String key = electionType + "_" + userEmail;
        Set<String> votedElections = sharedPreferences.getStringSet(KEY_VOTED_ELECTIONS, new HashSet<>());
        return votedElections.contains(key);
    }

    public void saveVote(String electionType, String userEmail, Candidate candidate) {
        // Sauvegarder la clé de vote
        String voteKey = electionType + "_" + userEmail;
        Set<String> votedElections = new HashSet<>(
                sharedPreferences.getStringSet(KEY_VOTED_ELECTIONS, new HashSet<>())
        );
        votedElections.add(voteKey);
        sharedPreferences.edit().putStringSet(KEY_VOTED_ELECTIONS, votedElections).apply();

        // Sauvegarder les détails du candidat
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String userKey = userEmail + "_" + electionType;

        editor.putString(KEY_CANDIDATE_NAME + userKey, candidate.getName());
        editor.putString(KEY_CANDIDATE_BIO + userKey, candidate.getBiography());
        editor.putString(KEY_CANDIDATE_OBJECTIVES + userKey, candidate.getObjectives());
        editor.putString(KEY_CANDIDATE_PROGRAM + userKey, candidate.getProgram());
        editor.putString(KEY_CANDIDATE_ELECTION_TYPE + userKey, candidate.getElectionType());

        editor.apply();
    }

    public Candidate getVotedCandidate(String electionType, String userEmail) {
        String userKey = userEmail + "_" + electionType;

        String name = sharedPreferences.getString(KEY_CANDIDATE_NAME + userKey, null);
        if (name == null) {
            return null; // Aucun vote trouvé
        }

        // Reconstruire l'objet Candidate
        Candidate candidate = new Candidate();
        candidate.setName(name);
        candidate.setBiography(sharedPreferences.getString(KEY_CANDIDATE_BIO + userKey, ""));
        candidate.setObjectives(sharedPreferences.getString(KEY_CANDIDATE_OBJECTIVES + userKey, ""));
        candidate.setProgram(sharedPreferences.getString(KEY_CANDIDATE_PROGRAM + userKey, ""));
        candidate.setElectionType(sharedPreferences.getString(KEY_CANDIDATE_ELECTION_TYPE + userKey, ""));

        return candidate;
    }

    public String getUserVotedElectionType(String userEmail) {
        Set<String> votedElections = sharedPreferences.getStringSet(KEY_VOTED_ELECTIONS, new HashSet<>());
        for (String voteKey : votedElections) {
            if (voteKey.endsWith("_" + userEmail)) {
                return voteKey.split("_")[0]; // Retourne le type d'élection
            }
        }
        return null;
    }

    // Méthode pour obtenir tous les types d'élections où l'utilisateur a voté
    public Set<String> getUserVotedElections(String userEmail) {
        Set<String> votedElections = sharedPreferences.getStringSet(KEY_VOTED_ELECTIONS, new HashSet<>());
        Set<String> userElections = new HashSet<>();

        for (String voteKey : votedElections) {
            if (voteKey.endsWith("_" + userEmail)) {
                userElections.add(voteKey.split("_")[0]);
            }
        }
        return userElections;
    }

    // Ajoutez ces constantes en haut de la classe
    private static final String KEY_CANDIDATE_VOTES = "candidate_votes_";
    private static final String KEY_TOTAL_VOTES = "total_votes_";

    // Méthodes pour gérer les compteurs de votes
    public void incrementCandidateVotes(String candidateName, String electionType) {
        String key = KEY_CANDIDATE_VOTES + electionType + "_" + candidateName;
        int currentVotes = sharedPreferences.getInt(key, 0);
        sharedPreferences.edit().putInt(key, currentVotes + 1).apply();

        // Incrémenter aussi le total des votes pour cette élection
        String totalKey = KEY_TOTAL_VOTES + electionType;
        int totalVotes = sharedPreferences.getInt(totalKey, 0);
        sharedPreferences.edit().putInt(totalKey, totalVotes + 1).apply();
    }

    public int getCandidateVotes(String candidateName, String electionType) {
        String key = KEY_CANDIDATE_VOTES + electionType + "_" + candidateName;
        return sharedPreferences.getInt(key, 0);
    }

    public int getTotalVotes(String electionType) {
        String key = KEY_TOTAL_VOTES + electionType;
        return sharedPreferences.getInt(key, 0);
    }

    public Set<String> getAllCandidates(String electionType) {
        Set<String> candidates = new HashSet<>();

        // Récupérer tous les candidats prédéfinis pour cette élection
        Set<String> predefinedCandidates = new HashSet<>();
        switch (electionType) {
            case "Presidential":
                predefinedCandidates.add("Kaïs Saïed");
                predefinedCandidates.add("Beji Caïd Essebsi");
                break;
            case "Legislative":
                predefinedCandidates.add("Ahmed Ben Salah");
                predefinedCandidates.add("Fatima Mansouri");
                break;
            case "Municipal":
                predefinedCandidates.add("Mouhamed Ali");
                predefinedCandidates.add("Leila Trabelsi");
                break;
            case "Union":
                predefinedCandidates.add("Samir Chennoufi");
                predefinedCandidates.add("Nadia Boussetta");
                break;
        }

        // Filtrer pour ne garder que les candidats qui ont au moins 1 vote
        for (String candidate : predefinedCandidates) {
            if (getCandidateVotes(candidate, electionType) > 0) {
                candidates.add(candidate);
            }
        }

        return candidates;
    }

}