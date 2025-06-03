package com.owca.logistics.plugin.core;

/**
 * PluginDescriptor menyimpan metadata deskriptif dari suatu plugin dalam sistem.
 * 
 * Metadata ini digunakan oleh aplikasi utama untuk:
 * <ul>
 *     <li>Menampilkan nama dan versi plugin di UI</li>
 *     <li>Membedakan plugin berdasarkan kategori (analytics, simulator, report, dll)</li>
 *     <li>Memastikan informasi author dapat ditelusuri</li>
 *     <li>Memberikan deskripsi singkat fungsi plugin</li>
 * </ul>
 *
 * Setiap plugin wajib menyediakan satu objek PluginDescriptor yang valid
 * melalui metode {@code IPlugin.getDescriptor()}.
 */
public class PluginDescriptor {

    /** Nama unik plugin — misalnya "Analytics", "Driver Simulator" */
    private final String name;

    /** Versi plugin — biasanya mengikuti format semver, contoh: "1.0.0" */
    private final String version;

    /** Nama pembuat plugin — digunakan untuk informasi dan kredit */
    private final String author;

    /** Deskripsi singkat tentang fungsi plugin */
    private final String description;

    /** Kategori plugin — digunakan untuk klasifikasi tampilan dan fungsi */
    private final PluginCategory category;

    /**
     * Membuat deskriptor baru untuk sebuah plugin.
     *
     * @param name Nama plugin
     * @param version Versi plugin
     * @param author Nama pengembang atau tim
     * @param description Deskripsi fungsi plugin
     * @param category Kategori fungsional plugin
     */
    public PluginDescriptor(
            String name,
            String version,
            String author,
            String description,
            PluginCategory category
    ) {
        this.name = name;
        this.version = version;
        this.author = author;
        this.description = description;
        this.category = category;
    }

    /**
     * @return Nama plugin
     */
    public String getName() {
        return name;
    }

    /**
     * @return Versi plugin (misal: "1.0.0")
     */
    public String getVersion() {
        return version;
    }

    /**
     * @return Nama pembuat plugin
     */
    public String getAuthor() {
        return author;
    }

    /**
     * @return Deskripsi fungsi plugin
     */
    public String getDescription() {
        return description;
    }

    /**
     * @return Kategori plugin
     */
    public PluginCategory getCategory() {
        return category;
    }

    /**
     * Menampilkan representasi string sederhana plugin,
     * berguna untuk debug atau tampilan di daftar plugin.
     *
     * @return format: "[Name] v[Version] by [Author]"
     */
    @Override
    public String toString() {
        return name + " v" + version + " by " + author;
    }

    /**
     * Enum kategori plugin yang dapat digunakan sistem utama
     * untuk klasifikasi dan pengelompokan dalam UI.
     */
    public enum PluginCategory {
        /** Plugin yang menampilkan grafik, statistik, atau visualisasi data */
        ANALYTICS,

        /** Plugin yang melakukan simulasi status, kurir, atau kondisi real-time */
        SIMULATOR,

        /** Plugin yang menghasilkan laporan dalam format seperti PDF */
        REPORT
    }
}
