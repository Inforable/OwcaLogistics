package com.owca.logistics.repository;

import com.owca.logistics.datastore.IDataStoreAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Dummy entity for testing
class DummyEntity {
    private final String id;
    DummyEntity(String id) { this.id = id; }
    String getId() { return id; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DummyEntity that = (DummyEntity) o;
        return id.equals(that.id);
    }
    @Override public int hashCode() { return id.hashCode(); }
}

// Dummy repository for testing
class DummyRepository extends AbstractFileRepository<DummyEntity, String> {
    public DummyRepository(String path, IDataStoreAdapter<DummyEntity> adapter) {
        super(path, adapter);
    }
    @Override
    protected String getEntityId(DummyEntity entity) {
        return entity.getId();
    }
}

public class AbstractFileRepositoryTest {
    private DummyRepository repo;
    private IDataStoreAdapter<DummyEntity> adapter;

    @BeforeEach
    void setUp() {
        adapter = mock(IDataStoreAdapter.class);
        // Simulasikan load data kosong
        when(adapter.load(anyString(), eq(DummyEntity.class))).thenReturn(List.of());
        repo = new DummyRepository("dummy_path.json", adapter);
    }

    @Test
    void testSaveAndFindById() {
        DummyEntity entity = new DummyEntity("ID1");
        repo.save(entity);
        Optional<DummyEntity> found = repo.findById("ID1");
        assertTrue(found.isPresent());
        assertEquals(entity, found.get());
    }

    @Test
    void testSaveUpdate() {
        DummyEntity entity = new DummyEntity("ID1");
        repo.save(entity);
        DummyEntity updated = new DummyEntity("ID1");
        repo.save(updated);
        List<DummyEntity> all = repo.findAll();
        assertEquals(1, all.size());
        assertEquals(updated, all.get(0));
    }

    @Test
    void testFindAll() {
        DummyEntity e1 = new DummyEntity("A");
        DummyEntity e2 = new DummyEntity("B");
        repo.save(e1);
        repo.save(e2);
        List<DummyEntity> all = repo.findAll();
        assertEquals(2, all.size());
        assertTrue(all.contains(e1));
        assertTrue(all.contains(e2));
    }

    @Test
    void testDeleteById() {
        DummyEntity e1 = new DummyEntity("A");
        repo.save(e1);
        repo.deleteById("A");
        assertFalse(repo.findById("A").isPresent());
    }

    @Test
    void testExistsById() {
        DummyEntity e1 = new DummyEntity("A");
        repo.save(e1);
        assertTrue(repo.existsById("A"));
        assertFalse(repo.existsById("B"));
    }

    @Test
    void testClearCache() {
        DummyEntity e1 = new DummyEntity("A");
        repo.save(e1);
        repo.clearCache();
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void testFlushToFileAndForceSave() {
        DummyEntity e1 = new DummyEntity("A");
        repo.save(e1);
        repo.flushToFile();
        verify(adapter, atLeastOnce()).save(anyList(), eq("dummy_path.json"));
        repo.forceSave();
        verify(adapter, atLeast(2)).save(anyList(), eq("dummy_path.json"));
    }

    @Test
    void testConstructorNullPath() {
        assertThrows(IllegalArgumentException.class, () -> new DummyRepository(null, adapter));
    }

    @Test
    void testConstructorNullAdapter() {
        assertThrows(IllegalArgumentException.class, () -> new DummyRepository("dummy_path.json", null));
    }
}