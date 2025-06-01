package com.owca.logistics.builder;

import java.util.ArrayList;
import java.util.List;

import com.owca.logistics.enums.ShipmentType;
import com.owca.logistics.model.CustomsInformation;
import com.owca.logistics.model.DomesticShipment;
import com.owca.logistics.model.InternationalShipment;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.model.Shipment;

public class ShipmentBuilder {
  private final String shipmentID; // Wajib ada saat builder dibuat
  private String destAddress;
  private ShipmentType type; // Penting untuk tipe konkret Shipment
  private String sender;
  private String senderTelephone;
  private String receiver;
  private String receiverTelephone;

  // Atribut tambahan atau koleksi
  private List<Parcel> itemList;
  private CustomsInformation customsData; // Spesifik untuk InternationalShipment

  /**
   * Konstruktor untuk ShipmentBuilder.
   * ID Pengiriman bersifat wajib.
   *
   * @param shipmentID ID unik untuk pengiriman.
   */
  public ShipmentBuilder(String shipmentID) {
    if (shipmentID == null || shipmentID.trim().isEmpty()) {
        throw new IllegalArgumentException("Shipment ID tidak boleh null atau kosong.");
    }
    this.shipmentID = shipmentID;
    this.itemList = new ArrayList<>(); // Inisialisasi item list
    this.type = ShipmentType.DOMESTIC; // Default ke DOMESTIC jika tidak dispesifikkan
  }

  public ShipmentBuilder withDestinationAddress(String destAddress) {
    this.destAddress = destAddress;
    return this;
  }

  public ShipmentBuilder withType(ShipmentType type) {
    if (type == null) {
      throw new IllegalArgumentException("Shipment type tidak boleh null.");
    }
    this.type = type;
    return this;
  }

  public ShipmentBuilder withSender(String senderName, String senderPhone) {
    this.sender = senderName;
    this.senderTelephone = senderPhone;
    return this;
  }

  public ShipmentBuilder withReceiver(String receiverName, String receiverPhone) {
    this.receiver = receiverName;
    this.receiverTelephone = receiverPhone;
    return this;
  }

  public ShipmentBuilder addParcel(Parcel parcel) {
    if (parcel != null) {
      this.itemList.add(parcel);
    }
    return this;
  }

  public ShipmentBuilder withParcels(List<Parcel> parcels) {
    if (parcels != null) {
      this.itemList = new ArrayList<>(parcels); // Gunakan salinan list
    }
    return this;
  }

  public ShipmentBuilder withCustomsInformation(CustomsInformation customsData) {
    this.customsData = customsData;
    // Jika ada customsData, otomatis set tipe ke INTERNATIONAL
    if (this.type != ShipmentType.INTERNATIONAL && customsData != null) {
      System.out.println("Informasi bea cukai ditambahkan, tipe pengiriman diubah menjadi INTERNASIONAL.");
      this.type = ShipmentType.INTERNATIONAL;
    }
    return this;
  }

  /**
   * Membangun objek Shipment (DomesticShipment atau InternationalShipment)
   * berdasarkan data yang telah dikonfigurasi.
   *
   * @return Objek Shipment yang telah dibangun.
   * @throws IllegalStateException jika data yang diperlukan tidak lengkap atau tidak konsisten.
   */
  public Shipment build() {
    // Validasi dasar sebelum membangun
    if (destAddress == null || destAddress.trim().isEmpty()) {
        throw new IllegalStateException("Alamat tujuan tidak boleh kosong.");
    }
    if (sender == null || sender.trim().isEmpty() || senderTelephone == null || senderTelephone.trim().isEmpty()) {
        throw new IllegalStateException("Informasi pengirim (nama dan telepon) tidak boleh kosong.");
    }
    if (receiver == null || receiver.trim().isEmpty() || receiverTelephone == null || receiverTelephone.trim().isEmpty()) {
        throw new IllegalStateException("Informasi penerima (nama dan telepon) tidak boleh kosong.");
    }

    Shipment shipment;

    if (this.type == ShipmentType.INTERNATIONAL) {
        if (this.customsData == null) {
            // Jika tipe INTERNATIONAL tapi tidak ada customsData, ini bisa jadi error
            // atau kita bisa membuat objek CustomsInformation default/kosong.
            // Untuk sekarang, kita anggap ini sebagai kondisi yang memerlukan customsData.
            // Atau, konstruktor InternationalShipment bisa menangani customsData null.
            // Berdasarkan konstruktor InternationalShipment Anda, customsData adalah parameter.
            // Jika ingin lebih fleksibel, InternationalShipment bisa punya konstruktor tanpa customsData,
            // atau customsData bisa null. Untuk saat ini, kita asumsikan wajib jika tipe INTERNASIONAL.
            throw new IllegalStateException("Pengiriman Internasional memerlukan informasi bea cukai (CustomsInformation).");
        }
        shipment = new InternationalShipment(
                this.shipmentID, this.destAddress, this.type,
                this.sender, this.senderTelephone, this.receiver, this.receiverTelephone,
                this.customsData
        );
    } else { // DOMESTIC atau tipe lain yang tidak internasional
        if (this.customsData != null) {
            System.err.println("Peringatan: Informasi bea cukai diberikan untuk pengiriman non-internasional dan akan diabaikan.");
        }
        shipment = new DomesticShipment(
                this.shipmentID, this.destAddress, this.type, // Pastikan tipe DOMESTIC jika tidak diset ke INTERNATIONAL
                this.sender, this.senderTelephone, this.receiver, this.receiverTelephone
        );
    }

    // Konstruktor dasar Shipment sudah menginisialisasi log, createdDate, latestUpdatedDate, dan status awal.
    // Kita perlu mengatur itemList yang sudah dikumpulkan oleh builder.
    // Metode addParcel di Shipment akan mengurus sinkronisasi status parsel.
    if (!this.itemList.isEmpty()) {
        for (Parcel p : this.itemList) {
            shipment.addParcel(p); // Menggunakan metode addParcel dari Shipment untuk memastikan status parsel juga diupdate
        }
    }
    // Jika ada atribut lain yang tidak di-cover oleh konstruktor dasar Shipment yang relevan
    // dan perlu diset dari builder, lakukan di sini.
    // Namun, berdasarkan konstruktor Shipment Anda, sebagian besar sudah ter-cover.

    return shipment;
  }
}

/* Contoh penggunaan
CustomsInformation customs = new CustomsInformation("TAXID123", "/docs/customs_doc.pdf");
Parcel parcel1 = new Parcel("P001", new Dimension(10,10,10), 500, "Buku");
Parcel parcel2 = new Parcel("P002", new Dimension(5,5,5), 200, "Pena");

Shipment internationalShipment = new ShipmentBuilder("INT001")
  .withDestinationAddress("123 Global St, World City")
  .withType(ShipmentType.INTERNATIONAL) // Bisa juga otomatis jika withCustomsInformation dipanggil
  .withSender("PT. Kirim Cepat", "021-555-1234")
  .withReceiver("John Doe", "+1-555-9876")
  .addParcel(parcel1)
  .addParcel(parcel2)
  .withCustomsInformation(customs)
  .build();

Shipment domesticShipment = new ShipmentBuilder("DOM001")
  .withDestinationAddress("Jl. Lokal No. 45, Kota Kita")
  // .withType(ShipmentType.DOMESTIC) // Default atau bisa diset eksplisit
  .withSender("Toko Sebelah", "0812-111-222")
  .withReceiver("Ani", "0813-333-444")
  .addParcel(new Parcel("P003", new Dimension(20,15,10), 1000, "Mainan"))
  .build();
*/
