package com.owca.logistics.model;

import java.time.LocalDateTime;

import com.owca.logistics.enums.UserRole;

public class Admin extends User {
  public Admin(){
    super();
  }
  
  public Admin(String userId, String username, String password, String fullName) {
    super(userId, username, password, fullName, UserRole.ADMIN);
  }
}
