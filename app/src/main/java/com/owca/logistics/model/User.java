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
  protected String fullname;
  protected UserRole role;
  protected LocalDateTime lastLogin;
  protected boolean isActive;

  public User() {
    this.isActive = true;
  }

  public User(String userID, String fullName, UserRole role) {
    this();
    this.userID = userID;
    this.fullname = fullName;
    this.role = role;
  }

  // Getters and setters
  public String getUserId() { return userID; }
  public void setUserId(String userId) { this.userID = userId; }

  public String getFullname() { return fullname; }
  public void setFullname(String fullName) { this.fullname = fullName; }

  public UserRole getRole() { return role; }
  public void setRole(UserRole role) { this.role = role; }

  public LocalDateTime getLastLogin() { return lastLogin; }
  public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

  public boolean isActive() { return isActive; }
  public void setActive(boolean active) { isActive = active; }
}
