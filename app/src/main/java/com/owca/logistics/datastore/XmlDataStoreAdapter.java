package com.owca.logistics.datastore;

import java.util.List;

public class XmlDataStoreAdapter<T> implements IDataStoreAdapter<T> {
    // XML data store adapter implementation
    
    @Override
    public void save(List<T> data, String filePath) {
        // XML save implementation
    }
    
    @Override
    public List<T> load(String filePath, Class<T> clazz) {
        // XML load implementation
        return null;
    }
}
