package com.example.vote_app;

public class Voter {
    private String voterId;
    private String fullName;
    private String email;
    private String votingZone;
    private String verificationStatus;
    private String registrationDate;

    public Voter(String voterId, String fullName, String email, String votingZone,
                 String verificationStatus, String registrationDate) {
        this.voterId = voterId;
        this.fullName = fullName;
        this.email = email;
        this.votingZone = votingZone;
        this.verificationStatus = verificationStatus;
        this.registrationDate = registrationDate;
    }

    // Getters
    public String getVoterId() { return voterId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getVotingZone() { return votingZone; }
    public String getVerificationStatus() { return verificationStatus; }
    public String getRegistrationDate() { return registrationDate; }
}