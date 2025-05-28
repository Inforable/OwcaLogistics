package com.owca.logistics.datastore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * Utility class for handling common file operations.
 * This class provides static methods for reading from and writing to files,
 * checking file existence, and ensuring directory structures.
 */
public class FileHandler {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private FileHandler() {
        // Utility class
    }

    /**
     * Ensures that the parent directory of the given file path exists.
     * If it doesn't exist, this method attempts to create it (and any necessary parent directories).
     *
     * @param filePath The full path to the file whose parent directory needs to exist.
     * @throws IOException If an I/O error occurs during directory creation.
     */
    public static void ensureParentDirectoryExists(String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path tidak boleh null atau kosong.");
        }
        Path path = Paths.get(filePath);
        Path parentDir = path.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            Files.createDirectories(parentDir);
            // System.out.println("Direktori dibuat: " + parentDir); // Untuk debugging
        }
    }

    /**
     * Writes string content to a file using UTF-8 encoding.
     * If the file exists, it will be overwritten.
     * If the parent directories do not exist, they will be created.
     *
     * @param filePath The path to the file where content will be written.
     * @param content  The string content to write to the file.
     * @throws IOException              If an I/O error occurs.
     * @throws IllegalArgumentException if filePath or content is null.
     */
    public static void writeStringToFile(String filePath, String content) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path tidak boleh null atau kosong.");
        }
        if (content == null) {
            throw new IllegalArgumentException("Konten tidak boleh null.");
        }
        ensureParentDirectoryExists(filePath);
        Path path = Paths.get(filePath);
        Files.write(path, content.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE,          // Buat file jika belum ada
                StandardOpenOption.WRITE,           // Buka untuk menulis
                StandardOpenOption.TRUNCATE_EXISTING); // Jika file ada, kosongkan sebelum menulis
    }

    /**
     * Reads the entire content of a file into a string, assuming UTF-8 encoding.
     *
     * @param filePath The path to the file to be read.
     * @return The content of the file as a string.
     * @throws IOException              If an I/O error occurs (e.g., file not found, read error).
     * @throws IllegalArgumentException if filePath is null or empty.
     */
    public static String readStringFromFile(String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path tidak boleh null atau kosong.");
        }
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            // Jika Anda ingin file yang tidak ada mengembalikan string kosong daripada error,
            // Anda bisa mengubah perilaku ini. Namun, melempar exception lebih informatif.
            throw new IOException("File tidak ditemukan: " + filePath);
        }
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

    /**
     * Checks if a file exists at the given path.
     *
     * @param filePath The path to the file.
     * @return {@code true} if the file exists, {@code false} otherwise.
     * Returns {@code false} if filePath is null or empty.
     */
    public static boolean fileExists(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return false;
        }
        return Files.exists(Paths.get(filePath));
    }

    /**
     * Checks if a file at the given path exists and has a size of 0 bytes.
     *
     * @param filePath The path to the file.
     * @return {@code true} if the file exists and is empty, {@code false} otherwise
     * (including if the file does not exist).
     */
    public static boolean isFileEmpty(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return true; // Anggap path null/kosong sebagai "file kosong" atau "tidak ada file"
        }
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            return true; // File yang tidak ada juga bisa dianggap "kosong" dari data
        }
        try {
            return Files.size(path) == 0;
        } catch (IOException e) {
            System.err.println("Gagal mendapatkan ukuran file: " + filePath + " - " + e.getMessage());
            return true; // Anggap error sebagai kondisi "kosong" untuk keamanan data load
        }
    }

    /**
     * Deletes a file if it exists. Does nothing if the file does not exist.
     *
     * @param filePath The path to the file to be deleted.
     * @return {@code true} if the file was deleted by this method;
     * {@code false} if the file could not be deleted because it did not exist.
     * @throws IOException If an I/O error occurs (e.g., permission issues).
     * @throws IllegalArgumentException if filePath is null or empty.
     */
    public static boolean deleteFile(String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path tidak boleh null atau kosong.");
        }
        Path path = Paths.get(filePath);
        return Files.deleteIfExists(path);
    }
}