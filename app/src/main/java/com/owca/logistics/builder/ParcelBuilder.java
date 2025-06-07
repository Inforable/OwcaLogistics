package com.owca.logistics.builder;

import com.owca.logistics.model.Dimension;
import com.owca.logistics.model.Parcel;

public class ParcelBuilder {
  private final String id;
  private float p;        
  private float l;        
  private float t;       
  private String unit;    
  private float weight;    // Berat dalam gram
  private String itemType;
  private String description; // Deskripsi barang dalam parsel

  /**
   * Konstruktor untuk ParcelBuilder.
   * ID Parsel bersifat wajib.
   *
   * @param id ID unik untuk parsel.
   */
  public ParcelBuilder(String id) {
    if (id == null || id.trim().isEmpty()) {
        throw new IllegalArgumentException("Parcel ID tidak boleh null atau kosong.");
    }
    this.id = id;
    this.unit = "cm"; // Default unit untuk dimensi
  }

  /**
   * Mengatur dimensi parsel.
   *
   * @param p Panjang parsel.
   * @param l Lebar parsel.
   * @param t Tinggi parsel.
   * @return ParcelBuilder instance untuk chaining.
   */
  public ParcelBuilder withDimensions(float p, float l, float t) {
    this.p = p;
    this.l = l;
    this.t = t;
    return this;
  }

  /**
   * Mengatur satuan untuk dimensi. Jika tidak dipanggil, defaultnya adalah "cm".
   *
   * @param unit Satuan dimensi (misalnya, "cm", "m").
   * @return ParcelBuilder instance untuk chaining.
   */
  public ParcelBuilder withUnit(String unit) {
    if (unit != null && !unit.trim().isEmpty()) {
      this.unit = unit;
    }
    return this;
  }

  /**
   * Mengatur berat parsel.
   *
   * @param weight Berat parsel dalam gram.
   * @return ParcelBuilder instance untuk chaining.
   */
  public ParcelBuilder withWeight(float weight) {
    this.weight = weight;
    return this;
  }

  /**
   * Mengatur jenis barang parsel.
   *
   * @param itemType Deskripsi jenis barang.
   * @return ParcelBuilder instance untuk chaining.
   */
  public ParcelBuilder withItemType(String itemType) {
    this.itemType = itemType;
    return this;
  }

  public ParcelBuilder withDescription(String description) {
    this.description = description;
    return this;
  }

  /**
   * Membangun objek Parcel berdasarkan data yang telah dikonfigurasi.
   * Status parsel akan secara otomatis diatur ke UNREGISTERED oleh konstruktor Parcel.
   *
   * @return Objek Parcel yang telah dibangun.
   * @throws IllegalStateException jika data yang diperlukan tidak lengkap.
   */
  public Parcel build() {
    // Validasi dasar
    if (p <= 0 || l <= 0 || t <= 0) {
      throw new IllegalStateException("Dimensi (p, l, t) harus lebih besar dari nol.");
    }
    if (weight <= 0) {
      throw new IllegalStateException("Berat harus lebih besar dari nol.");
    }
    if (itemType == null || itemType.trim().isEmpty()) {
      throw new IllegalStateException("Jenis barang tidak boleh kosong.");
    }

    Dimension dimension = new Dimension(this.p, this.l, this.t, this.unit);
    
    // Konstruktor Parcel akan mengatur status default ke UNREGISTERED
    return new Parcel(this.id, dimension, this.weight, this.itemType);
  }
}
