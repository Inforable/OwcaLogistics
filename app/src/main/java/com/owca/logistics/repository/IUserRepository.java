package com.owca.logistics.repository;

import java.util.Optional;

import com.owca.logistics.model.Admin;
import com.owca.logistics.model.User;

public interface IUserRepository extends IRepository<User, String> {
  Optional<User> findByFullname(String fullname);
  Optional<Admin> findByUsername(String username);
}
