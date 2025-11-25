package com.example.vote_app;

public class Candidate {
    private String name;
    private String biography;
    private String objectives;
    private String program;
    private String electionType;

    public Candidate() {}

    public Candidate(String name, String biography, String objectives, String program,
                      String electionType) {
        this.name = name;
        this.biography = biography;
        this.objectives = objectives;
        this.program = program;
        this.electionType = electionType;
    }

    // Getters et Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBiography() { return biography; }
    public void setBiography(String biography) { this.biography = biography; }

    public String getObjectives() { return objectives; }
    public void setObjectives(String objectives) { this.objectives = objectives; }

    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }


    public String getElectionType() { return electionType; }
    public void setElectionType(String electionType) { this.electionType = electionType; }
}