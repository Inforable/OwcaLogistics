package com.owca.logistics.repository;

import java.lang.reflect.ParameterizedType; // Pastikan import ini sesuai
import java.util.ArrayList; // Meskipun mungkin tidak dilempar langsung dari sini jika adapter menangani
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock; // Untuk thread-safety sederhana

import com.owca.logistics.datastore.IDataStoreAdapter;

public abstract class AbstractFileRepository<T, ID> implements IRepository<T, ID> {

    protected final String dataFilePath;
    protected final IDataStoreAdapter<T> dataStoreAdapter;
    protected final Class<T> entityClass; // Tipe kelas entitas
    protected List<T> entitiesCache; // Cache data di memori, gunakan implementasi yang thread-safe
    protected final ReadWriteLock lock = new ReentrantReadWriteLock(); // Untuk sinkronisasi akses
    protected boolean hasUnsavedChanges = false;

    /**
     * Konstruktor untuk AbstractFileRepository.
     *
     * @param dataFilePath     Path ke file data.
     * @param dataStoreAdapter Adapter untuk membaca/menulis data.
     */
    @SuppressWarnings("unchecked")
    public AbstractFileRepository(String dataFilePath, IDataStoreAdapter<T> dataStoreAdapter) {
        if (dataFilePath == null || dataFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Data file path tidak boleh null atau kosong.");
        }
        if (dataStoreAdapter == null) {
            throw new IllegalArgumentException("Data store adapter tidak boleh null.");
        }
        this.dataFilePath = dataFilePath;
        this.dataStoreAdapter = dataStoreAdapter;

        // Mendapatkan Class<T> menggunakan refleksi dari kelas turunan
        // Ini mengasumsikan kelas turunan akan secara eksplisit menentukan T
        // Contoh: public class CourierRepository extends AbstractFileRepository<Courier, String>
        this.entityClass = (Class<T>) ((ParameterizedType) getClass()
                .getGenericSuperclass()).getActualTypeArguments()[0];

        this.entitiesCache = new CopyOnWriteArrayList<>(loadDataFromFile()); // Gunakan CopyOnWriteArrayList untuk thread-safety
    }

    /**
     * Metode abstrak yang harus diimplementasikan oleh kelas turunan
     * untuk mendapatkan ID dari sebuah entitas.
     * @param entity Entitas yang akan diambil ID-nya.
     * @return ID dari entitas.
     */
    protected abstract ID getEntityId(T entity);

    /**
     * Memuat semua data dari file menggunakan dataStoreAdapter.
     * Jika terjadi error atau file tidak ada, mengembalikan list kosong.
     * @return List entitas yang dimuat.
     */
    private List<T> loadDataFromFile() {
        // Tidak perlu lock di sini karena ini dipanggil hanya sekali dari konstruktor
        // atau jika kita memutuskan untuk memiliki metode reload terpisah yang di-lock.
        try {
            // Menggunakan this.entityClass yang sudah didapatkan dari refleksi
            List<T> loadedEntities = dataStoreAdapter.load(dataFilePath, this.entityClass);
            return (loadedEntities != null) ? loadedEntities : new ArrayList<>();
        } catch (Exception e) { // Tangkap Exception umum dari adapter jika ada
            System.err.println("Gagal memuat data dari file: " + dataFilePath + ". Error: " + e.getMessage());
            // Mengembalikan list kosong sebagai fallback
            return new ArrayList<>();
        }
    }

    /**
     * Menyimpan semua entitas dari cache ke file menggunakan dataStoreAdapter.
     */
    protected void saveDataToFile() {
        lock.writeLock().lock();
        try {
            dataStoreAdapter.save(new ArrayList<>(entitiesCache), dataFilePath); // Kirim salinan untuk di-save
        } catch (Exception e) { // Tangkap Exception umum dari adapter jika ada
            System.err.println("Gagal menyimpan data ke file: " + dataFilePath + ". Error: " + e.getMessage());
            // Pertimbangkan strategi error handling yang lebih baik,
            // misalnya melempar custom DataPersistenceException
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public T save(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entitas yang disimpan tidak boleh null.");
        }

        lock.writeLock().lock();
        try {
            ID entityId = getEntityId(entity);
            // Cek apakah entitas sudah ada untuk pembaruan atau pembuatan baru
            Optional<T> existingEntityOpt = entitiesCache.stream()
                    .filter(e -> getEntityId(e).equals(entityId))
                    .findFirst();

            if (existingEntityOpt.isPresent()) {
                // Update: Hapus yang lama, tambahkan yang baru (atau update fieldnya jika objeknya sama)
                entitiesCache.remove(existingEntityOpt.get());
            }
            entitiesCache.add(entity); // Tambahkan entitas baru atau yang sudah diperbarui
            hasUnsavedChanges = true;
            return entity;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public Optional<T> findById(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                                .filter(entity -> getEntityId(entity).equals(id))
                                .findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<T> findAll() {
        lock.readLock().lock();
        try {
            // Mengembalikan salinan list untuk mencegah modifikasi dari luar cache
            return new ArrayList<>(entitiesCache);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void deleteById(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID untuk penghapusan tidak boleh null.");
        }
        lock.writeLock().lock();
        try {
            boolean removed = entitiesCache.removeIf(entity -> getEntityId(entity).equals(id));
            if (removed) {
                hasUnsavedChanges = true;
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean existsById(ID id) {
        if (id == null) {
            return false;
        }
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                                .anyMatch(entity -> getEntityId(entity).equals(id));
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Metode untuk me-refresh cache dari file.
     * Bisa berguna jika file diubah oleh proses eksternal (meskipun jarang untuk aplikasi ini).
     */
    /**
     * Flush semua perubahan ke file
     */
    public void flushToFile() {
        if (hasUnsavedChanges) {
            saveDataToFile();
            hasUnsavedChanges = false;
        }
    }

    /**
     * Force save ke file (misalnya untuk backup berkala)
     */
    public void forceSave() {
        saveDataToFile();
        hasUnsavedChanges = false;
    }

    @Override
    public void clearCache() {
        lock.writeLock().lock();
        try {
            if (this.entitiesCache != null) {
                this.entitiesCache.clear();
            }
            this.hasUnsavedChanges = true; 
        } finally {
            lock.writeLock().unlock();
        }
    }
}