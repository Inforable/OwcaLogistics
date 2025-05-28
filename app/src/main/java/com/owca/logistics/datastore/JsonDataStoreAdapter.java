package com.owca.logistics.datastore;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class JsonDataStoreAdapter<T> implements IDataStoreAdapter<T> {

    private final ObjectMapper objectMapper;

    public JsonDataStoreAdapter() {
        this.objectMapper = new ObjectMapper();
        // Konfigurasi ObjectMapper agar JSON mudah dibaca (pretty print)
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        // Registrasi modul untuk menangani tipe Java 8+ Date/Time (LocalDateTime, LocalDate)
        this.objectMapper.registerModule(new JavaTimeModule());
        // Konfigurasi agar tanggal tidak ditulis sebagai timestamp numerik, tapi sebagai string ISO
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /**
     * Menyimpan list data objek ke file JSON.
     *
     * @param data     List objek yang akan disimpan.
     * @param filePath Path lengkap ke file tujuan.
     */
    @Override
    public void save(List<T> data, String filePath) {
        if (data == null) {
            System.err.println("Peringatan: Data untuk disimpan adalah null. File tidak akan diubah: " + filePath);
            //` throw IllegalArgumentException("Data tidak boleh null");
            return;
        }
        try {
            File file = new File(filePath);
            // Membuat direktori induk jika belum ada
            Path parentDir = Paths.get(filePath).getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
            }
            objectMapper.writeValue(file, data);
        } catch (JsonProcessingException e) {
            System.err.println("Gagal melakukan serialisasi data ke JSON untuk file: " + filePath + " - Pesan: " + e.getMessage());
            // throw new DataPersistenceException("Gagal serialisasi data ke JSON: " + filePath, e); // Contoh custom exception
        } catch (IOException e) {
            System.err.println("Gagal menulis data ke file JSON: " + filePath + " - Pesan: " + e.getMessage());
            // throw new DataPersistenceException("Gagal menulis data ke file: " + filePath, e); // Contoh custom exception
        }
    }

    /**
     * Memuat list data objek dari file JSON.
     *
     * @param filePath     Path lengkap ke file sumber.
     * @param elementClass Kelas dari elemen individu dalam list (misalnya, Courier.class).
     * @return List objek yang dimuat. Mengembalikan list kosong jika file tidak ada, kosong, atau terjadi error.
     */
    @Override
    public List<T> load(String filePath, Class<T> elementClass) {
        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) {
            // File tidak ada atau kosong, kembalikan list kosong sebagai indikasi belum ada data.
            return new ArrayList<>();
        }
        try {
            // Membuat tipe CollectionType untuk List<T> secara dinamis
            CollectionType listType = objectMapper.getTypeFactory()
                                                  .constructCollectionType(List.class, elementClass);
            return objectMapper.readValue(file, listType);
        } catch (JsonProcessingException e) {
            System.err.println("Gagal melakukan deserialisasi data dari JSON untuk file: " + filePath + " - File mungkin korup atau format tidak sesuai. - Pesan: " + e.getMessage());
            // throw new DataPersistenceException("Gagal deserialisasi data dari JSON: " + filePath, e); // Contoh custom exception
        } catch (IOException e) {
            System.err.println("Gagal membaca data dari file JSON: " + filePath + " - Pesan: " + e.getMessage());
            // throw new DataPersistenceException("Gagal membaca data dari file: " + filePath, e); // Contoh custom exception
        }
        // Jika terjadi error, kembalikan list kosong untuk mencegah null pointer dan memungkinkan aplikasi tetap berjalan (meskipun data tidak termuat)
        // Atau, bisa pilih untuk melempar RuntimeException jika pemuatan data adalah krusial.
        return new ArrayList<>();
    }
}