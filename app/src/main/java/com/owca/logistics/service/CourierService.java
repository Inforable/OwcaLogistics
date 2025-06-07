package com.owca.logistics.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.owca.logistics.enums.Gender;
import com.owca.logistics.model.Courier;
import com.owca.logistics.model.User;
import com.owca.logistics.repository.IUserRepository;

public class CourierService implements ICourierService {

    private final IUserRepository userRepository;
    // private final IAuthenticationService authenticationService; // Jika perlu cek hak akses Admin

    public CourierService(IUserRepository userRepository /*, IAuthenticationService authService */) {
        if (userRepository == null) {
            throw new IllegalArgumentException("UserRepository tidak boleh null.");
        }
        this.userRepository = userRepository;
        // this.authenticationService = authService;
    }

    @Override
    public Courier addNewCourier(String userId, String fullName, Gender gender, String profilPicPath, LocalDate birthDate) {
        // Validasi input (sesuai spesifikasi dan asumsi model)
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID kurir tidak boleh kosong.");
        }
        if (fullName == null || fullName.trim().length() < 3) {
            throw new IllegalArgumentException("Nama lengkap kurir minimal 3 karakter."); // Sesuai spek
        }
        if (gender == null) {
            throw new IllegalArgumentException("Jenis kelamin kurir tidak boleh kosong.");
        }
        if (birthDate == null) {
            throw new IllegalArgumentException("Tanggal lahir kurir tidak boleh kosong.");
        }

        // Cek keunikan userId
        if (userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User ID '" + userId + "' sudah digunakan.");
        }

        // Cek keunikan fullName khusus untuk Kurir
        Optional<Courier> existingCourierByFullName = userRepository.findCourierByFullname(fullName);
        if (existingCourierByFullName.isPresent()) {
            throw new IllegalArgumentException("Nama lengkap '" + fullName + "' sudah digunakan oleh kurir lain.");
        }

        // Menggunakan model User dan Courier yang sudah direfactor (username & password hanya di Admin)
        // Konstruktor Courier: userId, fullName, gender, profilPicPath, birthDate
        Courier courier = new Courier(userId, fullName, gender, birthDate);
        courier.setProfilPicPath(profilPicPath);
        // newCourier.setRole(UserRole.COURIER); // Seharusnya sudah di-set di konstruktor Courier
        // newCourier.setActive(true); // Seharusnya sudah di-set di konstruktor User/Courier
        // newCourier.setLastLogin(null); // Default untuk user baru

        User savedUser = userRepository.save(courier);
        return (Courier) savedUser; // Casting karena save di IUserRepository mengembalikan User
    }

    @Override
    public Optional<Courier> updateCourier(String courierId, String newFullName, Gender newGender,
                                           String newProfilPicPath, LocalDate newBirthDate, Boolean isActive) {
        // ensureAdminPrivileges(); // Jika hanya Admin yang boleh update

        if (courierId == null || courierId.trim().isEmpty()) {
            throw new IllegalArgumentException("Courier ID tidak boleh kosong untuk pembaruan.");
        }

        Optional<Courier> courierOpt = userRepository.findCourierById(courierId);
        if (!courierOpt.isPresent()) {
            return Optional.empty(); // Kurir tidak ditemukan
        }

        Courier courierToUpdate = courierOpt.get();

        boolean changed = false;
        if (newFullName != null) {
            if (newFullName.trim().length() < 3) {
                throw new IllegalArgumentException("Nama lengkap baru kurir minimal 3 karakter.");
            }
            // Cek keunikan jika fullName diubah dan berbeda dari yang lama
            if (!courierToUpdate.getFullname().equals(newFullName)) {
                Optional<Courier> existingCourierByNewFullName = userRepository.findCourierByFullname(newFullName);
                if (existingCourierByNewFullName.isPresent() && !existingCourierByNewFullName.get().getUserId().equals(courierId)) {
                    throw new IllegalArgumentException("Nama lengkap '" + newFullName + "' sudah digunakan oleh kurir lain.");
                }
            }
            courierToUpdate.setFullname(newFullName);
            changed = true;
        }

        if (newGender != null) {
            courierToUpdate.setGender(newGender);
            changed = true;
        }

        if (newProfilPicPath != null) { // Memungkinkan string kosong untuk menghapus path
            courierToUpdate.setProfilPicPath(newProfilPicPath);
            changed = true;
        }

        if (newBirthDate != null) {
            courierToUpdate.setBirthDate(newBirthDate);
            changed = true;
        }

        if (isActive != null && courierToUpdate.isActive() != isActive) {
            courierToUpdate.setActive(isActive);
            changed = true;
        }

        if (changed) {
            // Jika ada perubahan, set lastLogin mungkin tidak relevan di sini,
            // tapi latestUpdatedDate di Shipment yang relevan.
            // User model tidak memiliki latestUpdatedDate.
            userRepository.save(courierToUpdate);
        }
        return Optional.of(courierToUpdate);
    }

    @Override
    public boolean softDeleteCourier(String courierId) {
        // ensureAdminPrivileges();

        if (courierId == null || courierId.trim().isEmpty()) return false;

        Optional<Courier> courierOpt = userRepository.findCourierById(courierId);
        if (courierOpt.isPresent()) {
            Courier courier = courierOpt.get();
            if (courier.isActive()) {
                courier.setActive(false);
                // courier.setLastLogin(LocalDateTime.now()); // Opsional, apakah perlu update lastLogin saat soft delete?
                userRepository.save(courier);
                return true;
            }
            return false; // Sudah tidak aktif, tidak ada yang diubah
        }
        return false; // Kurir tidak ditemukan
    }

    @Override
    public Optional<Courier> getCourierById(String courierId) {
        if (courierId == null || courierId.trim().isEmpty()) return Optional.empty();
        return userRepository.findCourierById(courierId);
    }

    @Override
    public List<Courier> getAllActiveCouriers() {
        return userRepository.findAllCouriers().stream()
                .filter(User::isActive)
                .collect(Collectors.toList());
    }

    @Override
    public List<Courier> getAllCouriers() {
        return userRepository.findAllCouriers();
    }

    @Override
    public Optional<Courier> findCourierByFullname(String fullname) {
        if (fullname == null || fullname.trim().isEmpty()) return Optional.empty();
        return userRepository.findCourierByFullname(fullname);
    }

    // private void ensureAdminPrivileges() {
    //     if (!authenticationService.isAuthenticated() ||
    //         authenticationService.getCurrentUserRole() != UserRole.ADMIN) {
    //         throw new OperationNotAllowedException("Operasi ini hanya diizinkan untuk Admin.");
    //     }
    // }
    public String generateNextCourierId() {
        List<String> existingIds = getAllCouriers().stream()
            .map(Courier::getUserId)
            .filter(id -> id != null && id.startsWith("CR"))
            .collect(Collectors.toList());

        int maxId = 0;
        
        for (String id : existingIds) {
            try {
                int idNum = Integer.parseInt(id.substring(2));
                maxId = Math.max(maxId, idNum);
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                
            }
        }
        return "CR" + String.format("%04d", maxId + 1);
    }
}
