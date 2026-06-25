package com.model; 

public class User {
    private int userId;
    private String fullName;
    private String email;
    private String username;
    private String role;
    private String status;
    
    // Constructor
    public User(int userId, String fullName, String email, String username, String role, String status) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.username = username;
        this.role = role;
        this.status = status;
    }
    
    // Getters 
    public int getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getStatus() { return status; }
    
    // Setters (omitted for brevity, but you can add them if needed)
}