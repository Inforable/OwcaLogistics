package com.owca.logistics.datastore;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class JsonDataStoreAdapterTest {

    static class Dummy {
        public String name;
        public int value;

        // Default constructor for Jackson
        public Dummy() {}
        public Dummy(String name, int value) {
            this.name = name;
            this.value = value;
        }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Dummy)) return false;
            Dummy dummy = (Dummy) o;
            return value == dummy.value && Objects.equals(name, dummy.name);
        }
        @Override
        public int hashCode() {
            return Objects.hash(name, value);
        }
    }

    private Path tempFile;
    private JsonDataStoreAdapter<Dummy> adapter;

    @BeforeEach
    void setUp() throws IOException {
        tempFile = Files.createTempFile("jsonadaptertest", ".json");
        adapter = new JsonDataStoreAdapter<>();
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
    }

    @Test
    void testSaveAndLoad() {
        List<Dummy> list = Arrays.asList(
                new Dummy("A", 1),
                new Dummy("B", 2)
        );
        adapter.save(list, tempFile.toString());
        List<Dummy> loaded = adapter.load(tempFile.toString(), Dummy.class);
        assertEquals(list, loaded);
    }

    @Test
    void testLoadEmptyFile() throws IOException {
        // Kosongkan file
        Files.write(tempFile, new byte[0]);
        List<Dummy> loaded = adapter.load(tempFile.toString(), Dummy.class);
        assertTrue(loaded.isEmpty());
    }

    @Test
    void testLoadFileNotExist() {
        String notExist = tempFile.getParent().resolve("notfound.json").toString();
        List<Dummy> loaded = adapter.load(notExist, Dummy.class);
        assertTrue(loaded.isEmpty());
    }

    @Test
    void testLoadCorruptFile() throws IOException {
        Files.write(tempFile, "not a json".getBytes());
        List<Dummy> loaded = adapter.load(tempFile.toString(), Dummy.class);
        assertTrue(loaded.isEmpty());
    }

    @Test
    void testSaveCreatesParentDir() throws IOException {
        Path dir = Files.createTempDirectory("jsonadapterdir");
        Path file = dir.resolve("subdir/test.json");
        List<Dummy> list = List.of(new Dummy("X", 99));
        adapter.save(list, file.toString());
        assertTrue(Files.exists(file));
        Files.deleteIfExists(file);
        Files.deleteIfExists(file.getParent());
        Files.deleteIfExists(dir);
    }
}