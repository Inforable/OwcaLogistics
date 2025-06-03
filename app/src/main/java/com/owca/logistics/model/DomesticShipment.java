package com.owca.logistics.model;

import java.time.LocalDateTime;
import java.util.List;

import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType;

public class DomesticShipment extends Shipment {

  // Konstruktor untuk pembuatan baru (assignedCourierId akan null dari superclass)
  public DomesticShipment(String shipmentID, String destAddress,
                          String sender, String senderTelephone, String receiver, String receiverTelephone) {
    super(shipmentID, destAddress, ShipmentType.DOMESTIC, // Tipe otomatis DOMESTIC
          sender, senderTelephone, receiver, receiverTelephone);
  }

  // Konstruktor untuk rekonstitusi dari data store
  public DomesticShipment(String shipmentID, String destAddress, ShipmentType type, ShipmentStatus status,
                          LocalDateTime createdDate, LocalDateTime latestUpdatedDate, List<ShipmentLog> log,
                          String sender, String senderTelephone, String receiver, String receiverTelephone,
                          List<Parcel> itemList, String assignedCourierId) { // Tambahkan assignedCourierId
    super(shipmentID, destAddress, (type != null ? type : ShipmentType.DOMESTIC), status, createdDate, latestUpdatedDate, log,
          sender, senderTelephone, receiver, receiverTelephone, itemList, assignedCourierId);
    if (this.type != ShipmentType.DOMESTIC) {
        // Atau throw exception jika tipe yang di-pass tidak sesuai
        System.err.println("Peringatan: DomesticShipment dibuat dengan tipe " + this.type + ". Seharusnya DOMESTIC.");
        this.type = ShipmentType.DOMESTIC;
    }
  }
}
