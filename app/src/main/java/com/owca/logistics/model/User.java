package com.owca.logistics.model;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.owca.logistics.enums.UserRole;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "userConcreteType",
    visible = true
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = Admin.class, name = "admin"),
    @JsonSubTypes.Type(value = Courier.class, name = "courier")
})
public abstract class User {
    
    @JsonProperty("userId")
    protected String userID;
    
    @JsonProperty("fullname")
    protected String fullname;
    
    @JsonProperty("role")
    protected UserRole role;
    
    @JsonProperty("lastLogin")
    protected LocalDateTime lastLogin;
    
    @JsonProperty("isActive")
    protected boolean isActive;

    // Constructors
    public User() {
        this.isActive = true;
    }

    public User(String userID, String fullname, UserRole role) {
        this();
        this.userID = userID;
        this.fullname = fullname;
        this.role = role;
    }

    @JsonProperty("userConcreteType")
    public String getUserConcreteType() {
        if (this instanceof Admin)   return "admin";
        if (this instanceof Courier) return "courier";
        return null;
    }

    @JsonProperty("userId")
    public String getUserId() { return userID; }
    
    @JsonProperty("userId")
    public void setUserId(String userId) { this.userID = userId; }
    
    @JsonProperty("fullname")
    public String getFullname() { return fullname; }
    
    @JsonProperty("fullname")
    public void setFullname(String fullname) { this.fullname = fullname; }
    
    @JsonProperty("role")
    public UserRole getRole() { return role; }
    
    @JsonProperty("role")
    public void setRole(UserRole role) { this.role = role; }
    
    @JsonProperty("lastLogin")
    public LocalDateTime getLastLogin() { return lastLogin; }
    
    @JsonProperty("lastLogin")
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
    
    @JsonProperty("isActive")
    public boolean isActive() { return isActive; }
    
    @JsonProperty("isActive")
    public void setActive(boolean active) { this.isActive = active; }
}