package com.owca.logistics.datastore;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

public class FileHandlerTest {

    private static Path tempDir;

    @BeforeAll
    static void setupAll() throws IOException {
        tempDir = Files.createTempDirectory("fh_test_");
    }

    @AfterAll
    static void tearDownAll() throws IOException {
        Files.walk(tempDir)
                .map(Path::toFile)
                .sorted((a, b) -> -a.compareTo(b))
                .forEach(java.io.File::delete);
    }

    @Test
    void testEnsureParentDirectoryExists_createsDir() throws IOException {
        Path file = tempDir.resolve("subdir/file.txt");
        assertFalse(Files.exists(file.getParent()));
        FileHandler.ensureParentDirectoryExists(file.toString());
        assertTrue(Files.exists(file.getParent()));
    }

    @Test
    void testEnsureParentDirectoryExists_nullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> FileHandler.ensureParentDirectoryExists(null));
        assertThrows(IllegalArgumentException.class, () -> FileHandler.ensureParentDirectoryExists("  "));
    }

    @Test
    void testWriteAndReadStringToFile() throws IOException {
        Path file = tempDir.resolve("writeRead.txt");
        String content = "Hello, FileHandler!";
        FileHandler.writeStringToFile(file.toString(), content);
        String read = FileHandler.readStringFromFile(file.toString());
        assertEquals(content, read);
    }

    @Test
    void testWriteStringToFile_nullArgs() {
        assertThrows(IllegalArgumentException.class, () -> FileHandler.writeStringToFile(null, "abc"));
        assertThrows(IllegalArgumentException.class, () -> FileHandler.writeStringToFile("abc.txt", null));
    }

    @Test
    void testReadStringFromFile_nullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> FileHandler.readStringFromFile(null));
        assertThrows(IllegalArgumentException.class, () -> FileHandler.readStringFromFile("  "));
    }

    @Test
    void testReadStringFromFile_fileNotExist() {
        Path file = tempDir.resolve("notexist.txt");
        assertThrows(IOException.class, () -> FileHandler.readStringFromFile(file.toString()));
    }

    @Test
    void testFileExists() throws IOException {
        Path file = tempDir.resolve("exists.txt");
        assertFalse(FileHandler.fileExists(file.toString()));
        Files.write(file, "x".getBytes());
        assertTrue(FileHandler.fileExists(file.toString()));
        assertFalse(FileHandler.fileExists(null));
        assertFalse(FileHandler.fileExists("  "));
    }

    @Test
    void testIsFileEmpty() throws IOException {
        Path file = tempDir.resolve("empty.txt");
        Files.createFile(file);
        assertTrue(FileHandler.isFileEmpty(file.toString()));
        Files.write(file, "abc".getBytes());
        assertFalse(FileHandler.isFileEmpty(file.toString()));
        assertTrue(FileHandler.isFileEmpty(null));
        assertTrue(FileHandler.isFileEmpty("  "));
        assertTrue(FileHandler.isFileEmpty(tempDir.resolve("notfound.txt").toString()));
    }

    @Test
    void testDeleteFile() throws IOException {
        Path file = tempDir.resolve("delete.txt");
        Files.write(file, "abc".getBytes());
        assertTrue(FileHandler.deleteFile(file.toString()));
        assertFalse(FileHandler.deleteFile(file.toString())); // Sudah tidak ada
    }

    @Test
    void testDeleteFile_nullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> FileHandler.deleteFile(null));
        assertThrows(IllegalArgumentException.class, () -> FileHandler.deleteFile("  "));
    }
}