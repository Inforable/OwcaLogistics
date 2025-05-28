package com.owca.logistics.datastore;

import java.util.List;

public interface IDataStoreAdapter<T> {
    void save(List<T> data, String filePath);

    /**
     * Memuat daftar objek dari file.
     * @param filePath Path ke file data.
     * @param elementClass Kelas dari elemen individu dalam list (misalnya, Courier.class).
     * @return List objek yang dimuat, atau list kosong jika file tidak ada/kosong atau terjadi error.
     */
    List<T> load(String filePath, Class<T> elementClass);
}