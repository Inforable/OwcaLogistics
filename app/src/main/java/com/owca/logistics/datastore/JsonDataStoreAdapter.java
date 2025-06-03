package com.owca.logistics.datastore;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class JsonDataStoreAdapter<T> implements IDataStoreAdapter<T> {
    private final ObjectMapper objectMapper;

    public JsonDataStoreAdapter() {
        ObjectMapper m = new ObjectMapper();
        m.registerModule(new JavaTimeModule());
        m.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        m.enable(SerializationFeature.INDENT_OUTPUT);
        m.setSerializationInclusion(JsonInclude.Include.ALWAYS);
        m.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this.objectMapper = m;
    }

    /**
     * Menyimpan list data objek ke file JSON.
     */
    @Override
    public void save(List<T> data, String filePath) {
        if (data == null) {
            System.err.println("Peringatan: Data untuk disimpan adalah null. File tidak akan diubah: " + filePath);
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
        } catch (IOException e) {
            System.err.println("Gagal menulis data ke file JSON: " + filePath + " - Pesan: " + e.getMessage());
        }
    }

    /**
     * Memuat list data objek dari file JSON.
     */
    @Override
    public List<T> load(String filePath, Class<T> elementClass) {
        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        try {
            CollectionType listType = objectMapper.getTypeFactory()
                                                  .constructCollectionType(List.class, elementClass);
            return objectMapper.readValue(file, listType);
        } catch (JsonProcessingException e) {
            System.err.println("Gagal melakukan deserialisasi data dari JSON untuk file: " + filePath + " - File mungkin korup atau format tidak sesuai. - Pesan: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Gagal membaca data dari file JSON: " + filePath + " - Pesan: " + e.getMessage());
        }
        return new ArrayList<>();
    }
}