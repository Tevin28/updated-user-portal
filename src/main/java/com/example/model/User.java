package com.example.model;

import java.sql.Timestamp;

public class User {
    private int id;
    private String username;
    private String email;         
    private String passwordHash;  
    private String fullName;      
    private String role;
    private String phone;         
    private String address;       
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String profilePic;

    // Getters and Setters 
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    
    public String getProfilePic() { return profilePic; }
    public void setProfilePic(String profilePic) { this.profilePic = profilePic; }

    // Returns true if the user has admin-level privileges 
    public boolean isAdmin() {
        return role != null && role.equalsIgnoreCase("admin");
    }

    // Returns the full name if present, otherwise returns the username 
    public String getDisplayName() {
        return (fullName != null && !fullName.isEmpty()) ? fullName : username;
    }
 
    @Override
    public String toString() {
        return "User{id=" + id +
                ", username='" + username + '\'' +
                ", email='" + maskEmail(email) + '\'' +
                ", fullName='" + maskName(fullName) + '\'' +
                ", role='" + role + '\'' +
                '}';
    }

    // Masking helpers to hide sensitive data in logs 
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "hidden";
        int atIndex = email.indexOf('@');
        return email.charAt(0) + "***" + email.substring(atIndex);
    }

    private String maskName(String name) {
        if (name == null || name.isEmpty()) return "hidden";
        return name.charAt(0) + "***";
    }
}
