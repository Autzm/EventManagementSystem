package com.eventapp.model;

public class User {
    public int id;
    public String email;
    public String password;
    public String role;
    public boolean approved;

    public User(int id, String email, String password, String role, boolean approved) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.role = role;
        this.approved = approved;
    }

    // Convenience constructor without approved (defaults true — used internally)
    public User(String email, String password, String role) {
        this.email = email;
        this.password = password;
        this.role = role;
        this.approved = true;
    }
}
