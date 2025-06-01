package com.owca.logistics.model;

import com.owca.logistics.enums.UserRole;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class Admin extends User {
  protected String username;
  protected String password;
  
  public Admin(String userId, String fullName, String username, String password) {
    super(userId, fullName, UserRole.ADMIN);
    this.username = username;
    this.password = password;
  }

  public String getUsername() { return username; }

  public String getPassword() { return password; }

  public void setUsername(String username) { this.username = username; }

  public void setPassword(String password) { this.password = password; }
}
