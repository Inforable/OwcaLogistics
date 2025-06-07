package com.owca.logistics.service;

import java.util.List;
import java.util.Optional;

import com.owca.logistics.enums.ShipmentStatus; // Digunakan untuk membuat pengiriman internasional
import com.owca.logistics.enums.ShipmentType; // Untuk pencarian
import com.owca.logistics.model.CustomsData;
import com.owca.logistics.model.SearchCriteria;
import com.owca.logistics.model.Shipment;

public interface IShipmentService {
  /**
   * Membuat pengiriman baru menggunakan ShipmentBuilder.
   *
   * @param shipmentID        ID unik untuk pengiriman.
   * @param destAddress       Alamat tujuan.
   * @param type              Tipe pengiriman (DOMESTIC atau INTERNATIONAL).
   * @param senderName        Nama pengirim.
   * @param senderPhone       Nomor telepon pengirim.
   * @param receiverName      Nama penerima.
   * @param receiverPhone     Nomor telepon penerima.
   * @param parcelIds         List ID dari parsel yang akan dimasukkan (parsel harus sudah ada dan berstatus REGISTERED).
   * @param customsData       Informasi bea cukai (hanya untuk tipe INTERNATIONAL, bisa null untuk DOMESTIC).
   * @return Objek Shipment yang berhasil dibuat dan disimpan.
   * @throws IllegalArgumentException jika input tidak valid, ID sudah ada, atau parsel tidak ditemukan/tidak valid.
   * @throws IllegalStateException jika ada aturan bisnis yang dilanggar.
   */
  Shipment createNewShipment(String shipmentID, String noResi, String destAddress, ShipmentType type,
  String senderName, String senderPhone, String receiverName, String receiverPhone,
  List<String> parcelIds, CustomsData customsData);

  /**
   * Mengambil data pengiriman berdasarkan ID-nya.
   *
   * @param shipmentId ID pengiriman.
   * @return Optional berisi objek Shipment jika ditemukan, atau Optional.empty() jika tidak.
   */
  Optional<Shipment> getShipmentById(String shipmentId);

  /**
   * Mengambil semua pengiriman yang terdaftar dalam sistem.
   *
   * @return List dari semua objek Shipment.
   */
  List<Shipment> getAllShipments();

  /**
   * Memperbarui status pengiriman. Metode ini akan dipanggil oleh Admin atau Kurir.
   * Akan memvalidasi transisi status dan hak akses.
   *
   * @param shipmentId ID pengiriman yang akan diperbarui statusnya.
   * @param newStatus  Status baru untuk pengiriman.
   * @param message    Pesan tambahan untuk log status.
   * @param actorId    ID dari pengguna (Admin/Kurir) yang melakukan perubahan (untuk validasi hak akses Kurir).
   * Bisa null jika dilakukan oleh Admin atau sistem.
   * @return Optional berisi objek Shipment yang telah diperbarui statusnya.
   * @throws IllegalArgumentException jika shipmentId atau newStatus null.
   * @throws IllegalStateException jika transisi status tidak valid atau pengguna tidak berhak.
   */
  Optional<Shipment> updateShipmentStatus(String shipmentId, ShipmentStatus newStatus, String message, String actorId);


  /**
   * Menambahkan parsel yang sudah ada (status REGISTERED) ke dalam pengiriman yang ada.
   *
   * @param shipmentId ID pengiriman.
   * @param parcelId   ID parsel yang akan ditambahkan.
   * @return Optional berisi objek Shipment yang telah diperbarui.
   * @throws IllegalArgumentException jika shipmentId atau parcelId null, atau parsel tidak ditemukan/tidak valid.
   * @throws IllegalStateException jika pengiriman tidak dalam status yang mengizinkan penambahan parsel.
   */
  Optional<Shipment> addParcelToShipment(String shipmentId, String parcelId);

  /**
   * Menghapus parsel dari pengiriman.
   *
   * @param shipmentId ID pengiriman.
   * @param parcelId   ID parsel yang akan dihapus.
   * @return Optional berisi objek Shipment yang telah diperbarui.
   * @throws IllegalArgumentException jika shipmentId atau parcelId null.
   * @throws IllegalStateException jika pengiriman tidak dalam status yang mengizinkan penghapusan parsel.
   */
  Optional<Shipment> removeParcelFromShipment(String shipmentId, String parcelId);

  /**
   * Mencari pengiriman berdasarkan kriteria tertentu.
   *
   * @param criteria Objek SearchCriteria yang berisi filter.
   * @return List dari objek Shipment yang cocok dengan kriteria.
   */
  List<Shipment> searchShipments(SearchCriteria criteria);

  /**
   * Mengambil daftar pengiriman yang relevan untuk dashboard Kurir.
   * Biasanya pengiriman dengan status "Menunggu Kurir" dan di-assign ke kurir tersebut.
   * (Spesifikasi tidak menyebutkan assignment kurir ke shipment secara eksplisit di awal,
   * jadi implementasi ini mungkin perlu disesuaikan atau kurir mengambil dari pool "Menunggu Kurir").
   *
   * @param courierId ID kurir.
   * @return List pengiriman untuk dashboard kurir.
   */
  List<Shipment> getShipmentsForCourierDashboard(String courierId);


  /**
   * Mengedit detail pengiriman yang sudah ada (misalnya alamat, penerima, pengirim).
   *
   * @param shipmentId ID pengiriman yang akan diedit.
   * @param destAddress Baru (jika ada perubahan).
   * @param senderName Baru (jika ada perubahan).
   * @param senderPhone Baru (jika ada perubahan).
   * @param receiverName Baru (jika ada perubahan).
   * @param receiverPhone Baru (jika ada perubahan).
   * @param customsData Baru (jika pengiriman internasional dan ada perubahan).
   * @return Optional berisi Shipment yang telah diperbarui.
   * @throws IllegalArgumentException jika input tidak valid.
   * @throws IllegalStateException jika pengiriman tidak dalam status yang memungkinkan pengeditan.
   */
  Optional<Shipment> editShipmentDetails(String shipmentId, String destAddress,
                                          String senderName, String senderPhone,
                                          String receiverName, String receiverPhone,
                                          CustomsData customsData);

    /**
     * Create new shipment with optional courier assignment (overloaded method)
     */
    Shipment createNewShipment(String shipmentID, String noResi, String destAddress, ShipmentType type,
                            String senderName, String senderPhone, String receiverName, String receiverPhone,
                            List<String> parcelIds, CustomsData customsData, String assignedCourierId);

  /**
   * Menghapus pengiriman.
   * Perlu dipertimbangkan aturan bisnisnya (misalnya, apakah boleh dihapus jika sudah dikirim).
   *
   * @param shipmentId ID pengiriman yang akan dihapus.
   * @return true jika berhasil dihapus, false jika tidak.
   * @throws IllegalStateException jika pengiriman tidak bisa dihapus.
   */
  boolean deleteShipment(String shipmentId);

  Optional<Shipment> updateShipment(String shipmentId, String noResi, String destAddress, ShipmentType type,
                                 String senderName, String senderPhone, String receiverName, String receiverPhone,
                                 List<String> parcelIds, CustomsData customsData);

    /**
     * Update shipment with optional courier assignment
     */
    Optional<Shipment> updateShipment(String shipmentId, String noResi, String destAddress, ShipmentType type,
    String senderName, String senderPhone, String receiverName, String receiverPhone,
    List<String> parcelIds, CustomsData customsData, String assignedCourierId);
 
    String generateNextShipmentId();

    String generateNextTrackingNumber();
}
