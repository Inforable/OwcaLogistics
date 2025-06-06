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
import com.owca.logistics.model.Shipment;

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
    public void save(List<T> entities, String filePath) {
        try {
            // Create parent directories if they don't exist
            Path path = Paths.get(filePath);
            Path parentDir = path.getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
                System.out.println("Created directories: " + parentDir);
            }
            // Add debug logging before serialization
            if (!entities.isEmpty()) {
                T firstEntity = entities.get(0);
                System.out.println("Serializing entity type: " + firstEntity.getClass().getSimpleName());
                
                // Log Jackson type info if it's a Shipment
                if (firstEntity instanceof Shipment) {
                    Shipment shipment = (Shipment) firstEntity;
                    System.out.println("Shipment type: " + shipment.getType());
                    System.out.println("Shipment class: " + shipment.getClass().getCanonicalName());
                }
            }
            
            String jsonData = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(entities);
            
            // Debug: Log first few lines of JSON
            String[] lines = jsonData.split("\n");
            System.out.println("First few lines of serialized JSON:");
            for (int i = 0; i < Math.min(10, lines.length); i++) {
                System.out.println("  " + lines[i]);
            }
            
            Files.write(Paths.get(filePath), jsonData.getBytes());
            System.out.println("Saved " + entities.size() + " entities to: " + filePath);
        } catch (Exception e) {
            System.err.println("Failed to save entities: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to save data", e);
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