package com.example.ecolim2.models;

public class User {
    private int id;
    private String name;
    private String email;
    private String password;
    private String specialty;

    public User() {}

    public User(String name, String email, String password, String specialty) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.specialty = specialty;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
}