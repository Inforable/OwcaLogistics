package com.owca.logistics.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.owca.logistics.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("admin")
public class Admin extends User {
    
    @JsonProperty("username")
    private String username;
    
    @JsonProperty("password")
    private String password;

    // Constructors
    public Admin() {
        super();
        setRole(UserRole.ADMIN);
    }

    public Admin(String userID, String fullname, String username, String password) {
        super(userID, fullname, UserRole.ADMIN);
        this.username = username;
        this.password = password;
    }

    // Getters and setters with @JsonProperty
    @JsonProperty("username")
    public String getUsername() {
        return username;
    }

    @JsonProperty("username")
    public void setUsername(String username) {
        this.username = username;
    }

    @JsonProperty("password")
    public String getPassword() {
        return password;
    }

    @JsonProperty("password")
    public void setPassword(String password) {
        this.password = password;
    }
}