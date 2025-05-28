package com.owca.logistics.enums;

/**
 * Enumeration for data store formats.
 * Sesuai spesifikasi, data disimpan dalam format JSON atau XML.
 */
public enum DataStoreFormat {
    JSON("json"),
    XML("xml");

    private final String fileExtension;

    DataStoreFormat(String fileExtension) {
        this.fileExtension = fileExtension;
    }

    public String getFileExtension() {
        return fileExtension;
    }

    /**
     * Returns DataStoreFormat from a string value (case-insensitive).
     * Defaults to JSON if the value is not recognized.
     * @param value The string value (e.g., "json", "xml").
     * @return The corresponding DataStoreFormat.
     */
    public static DataStoreFormat fromString(String value) {
        if (value != null) {
            for (DataStoreFormat format : DataStoreFormat.values()) {
                if (value.equalsIgnoreCase(format.name()) || value.equalsIgnoreCase(format.getFileExtension())) {
                    return format;
                }
            }
        }
        return JSON; // Default ke JSON jika tidak dikenali atau null
    }
}
