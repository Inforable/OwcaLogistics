package com.owca.logistics.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.owca.logistics.enums.UserRole;

/**
 * Base User model class
 */

@JsonTypeInfo(
  use = JsonTypeInfo.Id.NAME,
  include = JsonTypeInfo.As.PROPERTY,
  property = "userConcreteType") // nama field untuk menyimpan info tipe
@JsonSubTypes({
  @JsonSubTypes.Type(value = Admin.class, name = "admin"),
  @JsonSubTypes.Type(value = Courier.class, name = "courier")
})
public abstract class User {
  protected String userID;
  protected String username;
  protected String password;
  protected String fullName;
  protected UserRole role;
  protected LocalDateTime lastLogin;
  protected boolean isActive;

  public User() {
    this.isActive = true;
  }

  public User(String userID, String username, String password, String fullName, UserRole role) {
    this();
    this.userID = userID;
    this.username = username;
    this.password = password;
    this.fullName = fullName;
    this.role = role;
  }

  // Getters and setters
  public String getUserId() { return userID; }
  public void setUserId(String userId) { this.userID = userID; }

  public String getUsername() { return username; }
  public void setUsername(String username) { this.username = username; }

  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }

  public String getFullName() { return fullName; }
  public void setFullName(String fullName) { this.fullName = fullName; }

  public UserRole getRole() { return role; }
  public void setRole(UserRole role) { this.role = role; }

  public LocalDateTime getLastLogin() { return lastLogin; }
  public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

  public boolean isActive() { return isActive; }
  public void setActive(boolean active) { isActive = active; }
}
