package com.owca.logistics.builder;

import java.util.ArrayList;
import java.util.List;

import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType;
import com.owca.logistics.model.CustomsData;
import com.owca.logistics.model.DomesticShipment;
import com.owca.logistics.model.InternationalShipment;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.model.Shipment;

public class ShipmentBuilder {
    // Atribut wajib untuk konstruktor Shipment dasar
    private final String shipmentID;
    private String noResi;  // Add noResi field
    private String destAddress;
    private ShipmentType type;
    private String sender;
    private String senderTelephone;
    private String receiver;
    private String receiverTelephone;
    private String assignedCourierId;
    private ShipmentStatus status = ShipmentStatus.SHIPMENT_PENDING; // Default status

    // Atribut tambahan atau koleksi
    private List<Parcel> itemList;
    private CustomsData customsData;  // Changed from CustomsInformation to CustomsData

    public ShipmentBuilder(String shipmentID) {
        if (shipmentID == null || shipmentID.trim().isEmpty()) {
            throw new IllegalArgumentException("Shipment ID tidak boleh null atau kosong.");
        }
        this.shipmentID = shipmentID;
        this.itemList = new ArrayList<>();
        this.type = ShipmentType.DOMESTIC; // Default
        this.assignedCourierId = null; // Default
    }

    // Add noResi builder method
    public ShipmentBuilder withNoResi(String noResi) {
        this.noResi = noResi;
        return this;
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
            this.itemList = new ArrayList<>(parcels);
        }
        return this;
    }

    public ShipmentBuilder withStatus(ShipmentStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Shipment status tidak boleh null.");
        }
        this.status = status;
        return this;
    }

    // Updated method name to match CustomsData
    public ShipmentBuilder withCustomsData(CustomsData customsData) {
        this.customsData = customsData;
        if (customsData != null && this.type != ShipmentType.INTERNATIONAL) {
            this.type = ShipmentType.INTERNATIONAL; // Otomatis set tipe jika ada customs data
        }
        return this;
    }

    public ShipmentBuilder withAssignedCourierId(String courierId) {
        this.assignedCourierId = courierId;
        return this;
    }

    public Shipment build() {
        // Validation - include noResi
        if (noResi == null || noResi.trim().isEmpty()) {
            throw new IllegalStateException("Nomor resi tidak boleh kosong.");
        }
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
                throw new IllegalStateException("Pengiriman Internasional memerlukan informasi bea cukai (CustomsData).");
            }
            
            // Updated constructor call to include noResi
            InternationalShipment international = new InternationalShipment(
                    this.shipmentID, this.noResi, this.destAddress,
                    this.sender, this.senderTelephone, this.receiver, this.receiverTelephone,
                    this.customsData
            );
            shipment = international;

        } else { // DOMESTIC
            if (this.customsData != null) {
                System.err.println("Peringatan: Informasi bea cukai diberikan untuk pengiriman non-internasional dan akan diabaikan.");
            }
            
            // Updated constructor call to include noResi
            DomesticShipment domestic = new DomesticShipment(
                    this.shipmentID, this.noResi, this.destAddress,
                    this.sender, this.senderTelephone, this.receiver, this.receiverTelephone
            );
            shipment = domestic;
        }
        
        // Set tipe secara eksplisit jika belum diatur oleh konstruktor turunan (seharusnya sudah)
        shipment.setType(this.type);

        // ✅ NEW: Handle courier assignment and status update
        if (this.assignedCourierId != null && !this.assignedCourierId.trim().isEmpty()) {
            // Set courier ID
            shipment.setAssignedCourierId(this.assignedCourierId);
            shipment.updateStatus(ShipmentStatus.SHIPMENT_PENDING, 
                                  "Shipment has been assigned to courier with ID: " + this.assignedCourierId + " - awaiting courier confirmation.");
            
            System.out.println("✅ Shipment created with courier assignment - Status: PENDING");
        } else {
            // ✅ Default status is already PENDING from constructor
            System.out.println("✅ Shipment created without courier - Status: PENDING");
        }

            // Tambahkan parsel menggunakan metode addParcel dari objek Shipment yang sudah dibuat
        if (!this.itemList.isEmpty()) {
            for (Parcel p : this.itemList) {
                shipment.addParcel(p);
            }
        }
        
        return shipment;
    }
}