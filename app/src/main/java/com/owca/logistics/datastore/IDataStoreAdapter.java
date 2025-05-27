package com.owca.logistics.datastore;

import java.util.List;

public interface IDataStoreAdapter<T> {
    void save(List<T> data, String filePath);
    List<T> load(String filePath, Class<T> clazz);
}
