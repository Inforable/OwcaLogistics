package com.owca.logistics.service;

import java.util.List;
import java.util.Optional; // Digunakan sebagai parameter jika update

import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.model.Dimension;
import com.owca.logistics.model.Parcel;

public interface IParcelService {
  /**
   * Mendaftarkan (membuat) parsel baru dalam sistem menggunakan ParcelBuilder.
   * Status parsel baru akan otomatis diatur ke REGISTERED oleh konstruktor Parcel
   * yang dipanggil oleh builder.
   *
   * @param parcelId  ID unik untuk parsel.
   * @param p         Panjang parsel.
   * @param l         Lebar parsel.
   * @param t         Tinggi parsel.
   * @param unit      Satuan untuk dimensi (misalnya "cm", "m"). Jika null atau kosong, default dari builder akan digunakan.
   * @param weight    Berat parsel dalam gram.
   * @param itemType  Deskripsi jenis barang dalam parsel.
   * @return Objek Parcel yang berhasil dibuat dan disimpan.
   * @throws IllegalArgumentException jika input tidak valid (misalnya ID kosong, dimensi/berat tidak positif)
   * atau parcelId sudah ada.
   */
  Parcel registerNewParcel(String parcelId, float p, float l, float t, String unit, float weight, String itemType, String description);

  /**
   * Mengambil data parsel berdasarkan ID-nya.
   *
   * @param parcelId ID parsel.
   * @return Optional berisi objek Parcel jika ditemukan, atau Optional.empty() jika tidak.
   */
  Optional<Parcel> getParcelById(String parcelId);

  /**
   * Mengambil semua parsel yang terdaftar dalam sistem.
   *
   * @return List dari semua objek Parcel.
   */
  List<Parcel> getAllParcels();

  /**
   * Memperbarui detail dari parsel yang sudah ada.
   * Hanya field yang relevan dan diizinkan untuk diubah yang akan diproses.
   *
   * @param parcelId        ID dari parsel yang akan diperbarui.
   * @param newDimension    Objek Dimension baru (jika ada perubahan). Dapat null jika dimensi tidak diubah.
   * @param newWeight       Berat baru dalam gram (jika ada perubahan). Dapat null.
   * @param newItemType     Jenis barang baru (jika ada perubahan). Dapat null atau string kosong.
   * @return Optional berisi objek Parcel yang telah diperbarui jika berhasil, atau Optional.empty() jika parsel tidak ditemukan.
   * @throws IllegalArgumentException jika input untuk pembaruan tidak valid (misalnya berat negatif).
   * @throws IllegalStateException jika parsel sudah dalam status yang tidak memungkinkan pembaruan detail.
   */
  Optional<Parcel> updateParcelDetails(String parcelId, Dimension newDimension, Float newWeight, String newItemType, String description);

  /**
   * Menghapus parsel dari sistem.
   * Implementasi harus memeriksa apakah parsel boleh dihapus (misalnya, statusnya REGISTERED).
   *
   * @param parcelId ID parsel yang akan dihapus.
   * @return true jika berhasil dihapus, false jika tidak (misalnya, parsel tidak ditemukan atau tidak bisa dihapus).
   * @throws IllegalStateException jika parsel tidak bisa dihapus karena sudah terkait pengiriman atau statusnya tidak memungkinkan.
   */
  boolean deleteParcel(String parcelId);

  /**
   * Mengambil semua parsel yang statusnya REGISTERED (belum dialokasikan ke pengiriman).
   *
   * @return List dari objek Parcel yang belum di-assign.
   */
  List<Parcel> getUnassignedParcels();

  /**
   * Mengubah status parsel.
   * Metode ini akan dipanggil oleh ShipmentService ketika status shipment berubah,
   * atau jika ada kebutuhan untuk mengubah status parsel secara manual dengan kondisi tertentu.
   *
   * @param parcelId ID parsel.
   * @param newStatus Status baru untuk parsel.
   * @return Optional berisi objek Parcel yang telah diperbarui statusnya, atau Optional.empty() jika parsel tidak ditemukan.
   */
  Optional<Parcel> updateParcelStatus(String parcelId, ParcelSystemStatus newStatus);

  String generateNextParcelId();

  void reserveParcelForShipment(String parcelId, String shipmentId);

  void clearParcelReservations(String shipmentId);

  List<Parcel> getAvailableParcelsForShipment(String shipmentId);
}
