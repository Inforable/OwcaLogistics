package com.owca.logistics.datastore;

import java.util.List;

public class JsonDataStoreAdapter<T> implements IDataStoreAdapter<T> {
    // JSON data store adapter implementation
    
    @Override
    public void save(List<T> data, String filePath) {
        // JSON save implementation
    }
    
    @Override
    public List<T> load(String filePath, Class<T> clazz) {
        // JSON load implementation
        return null;
    }
}
