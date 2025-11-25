package com.example.vote_app;

public class User {
    private String fullname;
    private String email;
    private String username;

    public User(String fullname, String email, String username) {
        this.fullname = fullname;
        this.email = email;
        this.username = username;
    }

    public String getFullname() {
        return fullname;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }
}