package com.owca.logistics.repository;

import java.util.List;
import java.util.Optional;

import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.model.Admin;
import com.owca.logistics.model.Courier;
import com.owca.logistics.model.User;

/**
 * Repository implementation for User entities.
 * Extends AbstractFileRepository to handle file-based persistence.
 * This repository will store instances of User's concrete subclasses
 * (e.g., Admin, Courier). The IDataStoreAdapter implementation
 * (e.g., JsonDataStoreAdapter with Jackson) must be configured to handle
 * polymorphism.
 */
public class UserRepository extends AbstractFileRepository<User, String> implements IUserRepository {

    // Path default untuk file data pengguna.
    private static final String DEFAULT_USER_DATA_FILE = "data/users.json"; // atau .xml

    /**
     * Constructor for UserRepository.
     *
     * @param dataStoreAdapter The data store adapter (e.g., JsonDataStoreAdapter or XmlDataStoreAdapter)
     * to be used for reading and writing user data.
     */
    public UserRepository(IDataStoreAdapter<User> dataStoreAdapter) {
        super(DEFAULT_USER_DATA_FILE, dataStoreAdapter);
    }

    /**
     * Constructor for UserRepository allowing a custom data file path.
     *
     * @param dataFilePath     The custom path to the user data file.
     * @param dataStoreAdapter The data store adapter to be used.
     */
    public UserRepository(String dataFilePath, IDataStoreAdapter<User> dataStoreAdapter) {
        super(dataFilePath, dataStoreAdapter);
    }

    /**
     * Mengambil ID dari objek User.
     *
     * @param user Objek User (atau turunannya, Admin/Courier).
     * @return String yang merupakan ID dari User.
     */
    @Override
    protected String getEntityId(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Objek User tidak boleh null untuk mendapatkan ID.");
        }
        return user.getUserId(); // Menggunakan getUserId() dari kelas User
    }

    // Catatan Penting untuk Serialisasi/Deserialisasi Polymorphic:
    // Sama seperti pada ShipmentRepository, jika digunakan Jackson untuk
    // JsonDataStoreAdapter, perlu ditambahkan anotasi seperti @JsonTypeInfo
    // dan @JsonSubTypes pada kelas abstrak User agar Jackson tahu cara membuat
    // instance dari kelas konkret yang benar (Admin atau Courier) saat deserialisasi.
    //
    // Contoh Anotasi di User.java (jika menggunakan Jackson):
    // @JsonTypeInfo(
    //   use = JsonTypeInfo.Id.NAME,
    //   include = JsonTypeInfo.As.PROPERTY,
    //   property = "userConcreteType") // nama field untuk menyimpan info tipe
    // @JsonSubTypes({
    //   @JsonSubTypes.Type(value = Admin.class, name = "admin"),
    //   @JsonSubTypes.Type(value = Courier.class, name = "courier")
    // })
    // public abstract class User { ... }

    // Metode spesifik untuk UserRepository bisa ditambahkan di sini jika diperlukan.
    // Misalnya: findByUsername(String username), findByRole(UserRole role), dll.
    @Override
    public Optional<User> findByFullname(String fullname) {
        if (fullname == null || fullname.trim().isEmpty()) {
            return Optional.empty();
        }
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                                .filter(user -> (fullname.toUpperCase()).equals((user.getFullname()).toUpperCase()))
                                .findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }
    @Override
    public Optional<Courier> findCourierByFullname(String fullname){
        if (fullname == null || fullname.trim().isEmpty()) {
            return Optional.empty();
        }
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                    .filter(user -> user instanceof Courier)
                    .map(user -> (Courier) user)
                    .filter(courier -> (fullname.toUpperCase()).equals((courier.getFullname()).toUpperCase()))
                    .findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }
        
    @Override
    public List<Courier> findAllCouriers(){
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                    .filter(user -> user instanceof Courier)
                    .map(user -> (Courier) user)
                    .collect(java.util.stream.Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }
    
    @Override
    public List<Admin> findAllAdmins(){
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                    .filter(user -> user instanceof Admin)
                    .map(user -> (Admin) user)
                    .collect(java.util.stream.Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }
        
    @Override
    public Optional<Courier> findCourierById(String id){
        if (id == null) {
            return Optional.empty();
        }
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                    .filter(user -> user instanceof Courier && id.equals(user.getUserId()))
                    .map(user -> (Courier) user)
                    .findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }
        
    @Override
    public Optional<Admin> findAdminById(String id){
        if (id == null) {
            return Optional.empty();
        }
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                    .filter(user -> user instanceof Admin && id.equals(user.getUserId()))
                    .map(user -> (Admin) user)
                    .findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Optional<Admin> findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                    .filter(user -> user instanceof Admin)
                    .map(user -> (Admin) user)
                    .filter(admin -> (username.toUpperCase()).equals((admin.getUsername()).toUpperCase()))
                    .findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }
}