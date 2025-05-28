package com.owca.logistics.model;

import com.owca.logistics.enums.UserRole;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class Admin extends User {
  public Admin(){
    super();
  }
  
  public Admin(String userId, String username, String password, String fullName) {
    super(userId, username, password, fullName, UserRole.ADMIN);
  }
}
