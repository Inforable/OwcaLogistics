package com.owca.logistics.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.cglib.core.Local;

import com.owca.logistics.enums.UserRole;
import com.owca.logistics.model.Admin;
import com.owca.logistics.model.Courier;
import com.owca.logistics.model.User;
import com.owca.logistics.repository.AbstractFileRepository;
import com.owca.logistics.repository.IUserRepository;

public class AuthenticationService implements IAuthenticationService {
    private static AuthenticationService instance;
    private User currentUser;
    private LocalDateTime lastLoginTime;
    private final IUserRepository userRepository;

    private AuthenticationService(IUserRepository userRepository) {
        this.userRepository = userRepository;
        this.currentUser = null;
    }

    public static AuthenticationService getInstance(IUserRepository userRepo) {
        if (instance == null) {
            if (userRepo == null) {
                throw new IllegalArgumentException("UserRepository tidak boleh null saat inisialisasi AuthenticationService.");
            }
            instance = new AuthenticationService(userRepo);
        }
        return instance;
    }

    @Override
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

    @Override
    public boolean loginCourier(String fullname){
        if (fullname == null) return false;
        
        System.out.println("\nAttempting courier login for: '" + fullname + "'");
        
        Optional<User> userOpt = userRepository.findByFullname(fullname);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            System.out.println("Found user: " + user.getFullname() + " (Type: " + user.getClass().getSimpleName() + ")");
            
            if (user instanceof Courier && user.isActive()) {
                this.currentUser = user;
                lastLoginTime = LocalDateTime.now();
                System.out.println("Courier login successful!");
                return true;
            } else {
                System.out.println("User is not an active courier");
            }
        } else {
            System.out.println("No user found with fullname: '" + fullname + "'");
            
            // Debug: Print all available users
            System.out.println("📋 Available users:");
            userRepository.findAll().forEach(u -> 
                System.out.println("  - '" + u.getFullname() + "' (" + u.getClass().getSimpleName() + ")")
            );
        }
        return false;
    }

    @Override
    public boolean logout(){
        try {
            if (userRepository instanceof AbstractFileRepository) {
                User user = getCurrentUser();
                user.setLastLogin(lastLoginTime);
                userRepository.save(user);
                ((AbstractFileRepository<?, ?>) userRepository).flushToFile();
            }
            this.currentUser = null;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public User getCurrentUser() {
        return currentUser;
    }

    @Override
    public UserRole getCurrentUserRole() {
        return (currentUser != null) ? currentUser.getRole() : null;
    }

    @Override
    public boolean isAuthenticated() {
        return currentUser != null;
    }

    @Override
    public String getPfpPath() {
        UserRole role = getCurrentUserRole();
        return (role != null) ? (role == UserRole.COURIER ) ? ((Courier) this.getCurrentUser()).getProfilPicPath()
            : "/images/admin_pfp.png" : null;
    }
}