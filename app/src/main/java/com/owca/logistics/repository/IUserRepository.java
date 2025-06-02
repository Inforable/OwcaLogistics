package com.owca.logistics.repository;

import java.util.List;
import java.util.Optional;

import com.owca.logistics.model.Admin;
import com.owca.logistics.model.Courier;
import com.owca.logistics.model.User;

public interface IUserRepository extends IRepository<User, String> {
  Optional<User> findByFullname(String fullname);
  Optional<Courier> findCourierByFullname(String fullname);
  Optional<Admin> findByUsername(String username);
  List<Courier> findAllCouriers();
  List<Admin> findAllAdmins();
  Optional<Courier> findCourierById(String id);
  Optional<Admin> findAdminById(String id);
}
