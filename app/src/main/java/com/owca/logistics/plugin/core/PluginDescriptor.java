package com.owca.logistics.plugin.core;

public class PluginDescriptor {
    private final String id;
    private final String name;
    private final String version;
    private final String description;
    private final String author;

    // Constructor
    public PluginDescriptor(String id, String name, String version, String description, String author) {
        this.id = id;
        this.name = name;
        this.version = version;
        this.description = description;
        this.author = author;
    }

    // Getter
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public String getDescription() {
        return description;
    }

    public String getAuthor() {
        return author;
    }

    @Override
    public String toString() {
        return String.format("%s v%s by %s", name, version, author);
    }
}
