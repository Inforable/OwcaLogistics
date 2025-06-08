package com.owca.logistics.service;

import com.owca.logistics.enums.UserRole;
import com.owca.logistics.model.User;

public interface IAuthenticationService {
  boolean loginAdmin(String username, String password);
  boolean loginCourier(String username);
  boolean logout();
  User getCurrentUser();
  UserRole getCurrentUserRole();
  boolean isAuthenticated();
  String getPfpPath();
}
