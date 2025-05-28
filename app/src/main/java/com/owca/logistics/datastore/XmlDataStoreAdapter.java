package com.owca.logistics.datastore;

import java.io.File; // atau javax.xml.bind.* untuk Java 8
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

public class XmlDataStoreAdapter<T> implements IDataStoreAdapter<T> {

    /**
     * Menyimpan list data objek ke file XML.
     *
     * @param data     List objek yang akan disimpan.
     * @param filePath Path lengkap ke file tujuan.
     */
    @Override
    public void save(List<T> data, String filePath) {
        if (data == null) {
            System.err.println("Peringatan: Data untuk disimpan adalah null. File XML tidak akan diubah: " + filePath);
            return;
        }
        try {
            // Membuat direktori induk jika belum ada
            Path parentDir = Paths.get(filePath).getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
            }

            // Kita memerlukan elementClass untuk membuat JAXBContext dengan benar jika list kosong.
            // Namun, jika list tidak kosong, kita bisa mendapatkan kelas dari elemen pertama.
            // Untuk generalisasi, lebih baik jika elementClass juga tersedia di sini.
            // Kita asumsikan untuk save, kita bisa mendapatkan kelas dari item pertama jika ada.
            Class<?>[] classesToBeBound;
            if (!data.isEmpty()) {
                classesToBeBound = new Class<?>[]{ListWrapper.class, data.get(0).getClass()};
            } else {
                // Jika data kosong, kita tidak bisa tahu tipe T secara pasti untuk JAXBContext
                // Ini adalah batasan jika kita tidak meneruskan elementClass ke metode save.
                // Salah satu solusinya adalah selalu menyimpan ListWrapper kosong.
                classesToBeBound = new Class<?>[]{ListWrapper.class};
            }

            JAXBContext context = JAXBContext.newInstance(classesToBeBound);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE); // Untuk XML yang mudah dibaca

            ListWrapper<T> wrapper = new ListWrapper<>(data);

            try (FileWriter writer = new FileWriter(filePath)) {
                marshaller.marshal(wrapper, writer);
            }

        } catch (JAXBException e) {
            System.err.println("Gagal melakukan marshalling data ke XML untuk file: " + filePath + " - Pesan: " + e.getMessage());
            e.printStackTrace(); // Lebih detail untuk debugging
        } catch (IOException e) {
            System.err.println("Gagal menulis data ke file XML: " + filePath + " - Pesan: " + e.getMessage());
        }
    }

    /**
     * Memuat list data objek dari file XML.
     *
     * @param filePath     Path lengkap ke file sumber.
     * @param elementClass Kelas dari elemen individu dalam list (misalnya, Courier.class).
     * Ini penting untuk JAXBContext.
     * @return List objek yang dimuat. Mengembalikan list kosong jika file tidak ada, kosong, atau terjadi error.
     */
    @Override
    @SuppressWarnings("unchecked") // Untuk cast dari Unmarshaller
    public List<T> load(String filePath, Class<T> elementClass) {
        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        try {
            // Kita perlu tahu elementClass untuk JAXBContext
            JAXBContext context = JAXBContext.newInstance(ListWrapper.class, elementClass);
            Unmarshaller unmarshaller = context.createUnmarshaller();

            try (FileReader reader = new FileReader(filePath)) {
                ListWrapper<T> wrapper = (ListWrapper<T>) unmarshaller.unmarshal(reader);
                return (wrapper != null && wrapper.getItems() != null) ? wrapper.getItems() : new ArrayList<>();
            }

        } catch (JAXBException e) {
            System.err.println("Gagal melakukan unmarshalling data dari XML untuk file: " + filePath + " - File mungkin korup atau format tidak sesuai. - Pesan: " + e.getMessage());
            e.printStackTrace(); // Lebih detail untuk debugging
        } catch (IOException e) {
            System.err.println("Gagal membaca data dari file XML: " + filePath + " - Pesan: " + e.getMessage());
        }
        return new ArrayList<>();
    }
}