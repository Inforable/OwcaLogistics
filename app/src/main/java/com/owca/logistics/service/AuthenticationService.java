package com.owca.logistics.service;

import java.time.LocalDateTime;
import java.util.Optional;

import com.owca.logistics.enums.UserRole;
import com.owca.logistics.model.Admin;
import com.owca.logistics.model.User;
import com.owca.logistics.repository.UserRepository;

public class AuthenticationService {
    private static AuthenticationService instance;
    private User currentUser;
    private final UserRepository userRepository;

    private AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.currentUser = null;
    }

    public static AuthenticationService getInstance(UserRepository userRepo) {
        if (instance == null) {
            if (userRepo == null) {
                throw new IllegalArgumentException("UserRepository tidak boleh null saat inisialisasi AuthenticationService.");
            }
            instance = new AuthenticationService(userRepo);
        }
        return instance;
    }

    public boolean loginAdmin(String username, String password){
        if (username == null || password == null) return false;
        Optional<Admin> userOpt = userRepository.findByUsername(username);

        if (userOpt.isPresent()) {
            Admin admin = userOpt.get();
            if (admin.getRole() == UserRole.ADMIN && admin instanceof Admin 
            && admin.getPassword().equals(password) && admin.isActive()) {
                this.currentUser = admin;
                admin.setLastLogin(LocalDateTime.now());
                userRepository.save(admin);
                return true;
            }
        }
        return false;
    }

    public boolean loginCourier(String username){
        if (username == null) return false;
        Optional<User> userOpt = userRepository.findByFullname(username);

        return userOpt.isPresent();
    }

    public boolean logout(){
        try {
            this.currentUser = null;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public UserRole getCurrentUserRole() {
        return (currentUser != null) ? currentUser.getRole() : null;
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }
}
