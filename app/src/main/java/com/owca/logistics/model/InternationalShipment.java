package com.owca.logistics.model;

import java.time.LocalDateTime;
import java.util.List;

import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType;

public class InternationalShipment extends Shipment {
    private CustomsInformation customsData;

    // Konstruktor untuk pembuatan baru
    public InternationalShipment(String shipmentID, String destAddress,
                                 String sender, String senderTelephone, String receiver, String receiverTelephone,
                                 CustomsInformation customsData) {
        super(shipmentID, destAddress, ShipmentType.INTERNATIONAL,
              sender, senderTelephone, receiver, receiverTelephone);
        if (customsData == null) {
            throw new IllegalArgumentException("CustomsInformation tidak boleh null untuk pengiriman internasional.");
        }
        this.customsData = customsData;
    }

    // Konstruktor untuk rekonstitusi dari data store
    public InternationalShipment(String shipmentID, String destAddress, ShipmentType type, ShipmentStatus status,
                                 LocalDateTime createdDate, LocalDateTime latestUpdatedDate, List<ShipmentLog> log,
                                 String sender, String senderTelephone, String receiver, String receiverTelephone,
                                 List<Parcel> itemList, String assignedCourierId, // Tambahkan assignedCourierId
                                 CustomsInformation customsData) {
        super(shipmentID, destAddress, (type != null ? type : ShipmentType.INTERNATIONAL), status, createdDate, latestUpdatedDate, log,
              sender, senderTelephone, receiver, receiverTelephone, itemList, assignedCourierId);
        this.customsData = customsData; // Bisa null jika dimuat dari data lama yang belum ada field ini
        if (this.type != ShipmentType.INTERNATIONAL) {
            System.err.println("Peringatan: InternationalShipment dibuat dengan tipe " + this.type + ". Seharusnya INTERNATIONAL.");
            this.type = ShipmentType.INTERNATIONAL;
        }
    }

    public CustomsInformation getCustomsData() {
        return customsData;
    }

    public void setCustomsData(CustomsInformation customsData) {
        if (this.type != ShipmentType.INTERNATIONAL && customsData != null) {
            throw new IllegalStateException("CustomsInformation hanya bisa diatur untuk pengiriman internasional.");
        }
        this.customsData = customsData;
        this.latestUpdatedDate = LocalDateTime.now();
    }
}