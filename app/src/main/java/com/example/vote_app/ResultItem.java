package com.example.vote_app;

public class ResultItem {
    private String candidateName;
    private int voteCount;
    private int percentage;
    private String electionType;

    public ResultItem() {}

    public ResultItem(String candidateName, int voteCount, int percentage, String electionType) {
        this.candidateName = candidateName;
        this.voteCount = voteCount;
        this.percentage = percentage;
        this.electionType = electionType;
    }

    // Getters et Setters
    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

    public int getVoteCount() { return voteCount; }
    public void setVoteCount(int voteCount) { this.voteCount = voteCount; }

    public int getPercentage() { return percentage; }
    public void setPercentage(int percentage) { this.percentage = percentage; }

    public String getElectionType() { return electionType; }
    public void setElectionType(String electionType) { this.electionType = electionType; }
}