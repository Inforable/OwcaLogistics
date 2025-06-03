package com.owca.logistics.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.owca.logistics.enums.ParcelSystemStatus; // Jika menggunakan JAXB
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType;

import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Abstract base class for shipments.
 */
@XmlRootElement // Untuk JAXB jika diperlukan
@JsonTypeInfo( // Untuk Jackson Polymorphism
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "shipmentConcreteType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = DomesticShipment.class, name = "domestic"),
    @JsonSubTypes.Type(value = InternationalShipment.class, name = "international")
})
public abstract class Shipment {
    protected String shipmentID;
    protected String destAddress;
    protected ShipmentType type;
    protected ShipmentStatus status;
    protected LocalDateTime createdDate;
    protected LocalDateTime latestUpdatedDate;
    protected List<ShipmentLog> log;
    protected String sender;
    protected String senderTelephone;
    protected String receiver;
    protected String receiverTelephone;
    protected List<Parcel> itemList;
    protected String assignedCourierId; // GAP DITAMBAHKAN: ID Kurir yang di-assign

    /**
     * Constructor for creating a new shipment with initial values.
     * assignedCourierId defaults to null.
     */
    public Shipment(String shipmentID, String destAddress, ShipmentType type,
                    String sender, String senderTelephone, String receiver, String receiverTelephone) {
        if (shipmentID == null || shipmentID.trim().isEmpty()) throw new IllegalArgumentException("Shipment ID tidak boleh kosong.");
        if (destAddress == null || destAddress.trim().isEmpty()) throw new IllegalArgumentException("Alamat tujuan tidak boleh kosong.");
        // Validasi lain untuk sender/receiver bisa ditambahkan di sini atau di service

        this.shipmentID = shipmentID;
        this.destAddress = destAddress;
        this.type = type;
        this.sender = sender;
        this.senderTelephone = senderTelephone;
        this.receiver = receiver;
        this.receiverTelephone = receiverTelephone;
        this.itemList = new ArrayList<>();
        this.log = new ArrayList<>();
        this.createdDate = LocalDateTime.now();
        this.latestUpdatedDate = LocalDateTime.now();
        this.assignedCourierId = null; // Default null saat pembuatan baru

        // Status awal dan log pertama
        // Memanggil updateStatus di akhir setelah semua field dasar diinisialisasi
        this.updateStatus(ShipmentStatus.SHIPMENT_PENDING, "Pengiriman dibuat dan menunggu konfirmasi.");
    }

    /**
     * Constructor for reconstituting a Shipment object from a data store.
     * Includes assignedCourierId.
     */
    public Shipment(String shipmentID, String destAddress, ShipmentType type, ShipmentStatus status,
                    LocalDateTime createdDate, LocalDateTime latestUpdatedDate, List<ShipmentLog> log,
                    String sender, String senderTelephone, String receiver, String receiverTelephone,
                    List<Parcel> itemList, String assignedCourierId) {
        this.shipmentID = shipmentID;
        this.destAddress = destAddress;
        this.type = type;
        this.status = status;
        this.createdDate = createdDate;
        this.latestUpdatedDate = latestUpdatedDate;
        this.log = (log != null) ? new ArrayList<>(log) : new ArrayList<>();
        this.sender = sender;
        this.senderTelephone = senderTelephone;
        this.receiver = receiver;
        this.receiverTelephone = receiverTelephone;
        this.itemList = (itemList != null) ? new ArrayList<>(itemList) : new ArrayList<>();
        this.assignedCourierId = assignedCourierId;
    }

    // Getters
    public String getShipmentID() { return shipmentID; }
    public String getDestAddress() { return destAddress; }
    public ShipmentType getType() { return type; }
    public ShipmentStatus getStatus() { return status; }
    public LocalDateTime getCreatedDate() { return createdDate; }
    public LocalDateTime getLatestUpdatedDate() { return latestUpdatedDate; }
    public List<ShipmentLog> getLog() { return log; }
    public String getSender() { return sender; }
    public String getSenderTelephone() { return senderTelephone; }
    public String getReceiver() { return receiver; }
    public String getReceiverTelephone() { return receiverTelephone; }
    public List<Parcel> getItemList() { return new ArrayList<>(itemList); }
    public String getAssignedCourierId() { return assignedCourierId; }

    // Setters
    public void setShipmentID(String shipmentID) { this.shipmentID = shipmentID; }
    public void setDestAddress(String destAddress) { this.destAddress = destAddress; }
    public void setType(ShipmentType type) { this.type = type; }
    
    // setStatus akan dikelola oleh updateStatus
    // setCreatedDate sebaiknya immutable
    // setLatestUpdatedDate akan diupdate oleh updateStatus
    public void setLog(List<ShipmentLog> log) {
        this.log = (log != null) ? new ArrayList<>(log) : new ArrayList<>();
    }
    public void setSender(String sender) { this.sender = sender; }
    public void setSenderTelephone(String senderTelephone) { this.senderTelephone = senderTelephone; }
    public void setReceiver(String receiver) { this.receiver = receiver; }
    public void setReceiverTelephone(String receiverTelephone) { this.receiverTelephone = receiverTelephone; }
    public void setItemList(List<Parcel> itemList) {
        // Saat mengganti seluruh list, pastikan status parsel juga disesuaikan
        this.itemList.clear();
        if (itemList != null) {
            for (Parcel p : itemList) {
                this.addParcel(p); // Gunakan addParcel untuk konsistensi status
            }
        }
    }
    public void setAssignedCourierId(String assignedCourierId) { // GAP DITAMBAHKAN
        this.assignedCourierId = assignedCourierId;
        this.latestUpdatedDate = LocalDateTime.now(); // Update tanggal pembaruan jika kurir diubah
        // Pertimbangkan untuk menambahkan log jika assignment kurir adalah event penting
        // this.log.add(new ShipmentLog(this.latestUpdatedDate, this.status, "Kurir di-assign: " + (assignedCourierId != null ? assignedCourierId : "Tidak ada")));
    }


    /**
     * Updates the shipment status, adds a log entry, and updates parcel statuses.
     * @param newStatus The new status for the shipment.
     * @param message A descriptive message for the status change.
     */
    public void updateStatus(ShipmentStatus newStatus, String message) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Status baru tidak boleh null.");
        }
        // Logika validasi transisi status bisa ditambahkan di sini jika menggunakan State Pattern
        // atau jika ada aturan transisi yang ketat yang tidak ditangani oleh service.
        this.status = newStatus;
        this.latestUpdatedDate = LocalDateTime.now();
        if (this.log == null) { // Pastikan log diinisialisasi
            this.log = new ArrayList<>();
        }
        this.log.add(new ShipmentLog(this.latestUpdatedDate, newStatus, message));

        // Update status semua parsel dalam itemList
        if (this.itemList != null) {
            for (Parcel parcel : this.itemList) {
                parcel.setStatus(mapShipmentStatusToParcelStatus(newStatus));
            }
        }
    }

    /**
     * Adds a parcel to the shipment and updates its status.
     * @param parcel The parcel to add.
     */
    public void addParcel(Parcel parcel) {
        if (parcel != null) {
            if (this.itemList == null) { // Pastikan itemList diinisialisasi
                this.itemList = new ArrayList<>();
            }
            // Cek apakah parsel sudah ada untuk menghindari duplikasi
            if (!this.itemList.stream().anyMatch(p -> p.getID().equals(parcel.getID()))) {
                this.itemList.add(parcel);
                parcel.setStatus(mapShipmentStatusToParcelStatus(this.status)); // Sesuaikan status parsel
                this.latestUpdatedDate = LocalDateTime.now();
            }
        }
    }

    /**
     * Removes a parcel from the shipment.
     * The status of the removed parcel should be handled by the service layer
     * (e.g., set back to REGISTERED).
     * @param parcel The parcel to remove.
     */
    public void removeParcel(Parcel parcel) {
        if (parcel != null && this.itemList != null) {
            boolean removed = this.itemList.removeIf(p -> p.getID().equals(parcel.getID()));
            if (removed) {
                this.latestUpdatedDate = LocalDateTime.now();
            }
        }
    }

    public void clearParcels() {
        if (this.itemList != null && !this.itemList.isEmpty()) {
            this.itemList.clear();
            this.latestUpdatedDate = LocalDateTime.now();
        }
    }

    private ParcelSystemStatus mapShipmentStatusToParcelStatus(ShipmentStatus shipmentStatus) {
        if (shipmentStatus == null) return ParcelSystemStatus.REGISTERED; // Default jika status shipment null
        switch (shipmentStatus) {
            case SHIPMENT_PENDING:
                return ParcelSystemStatus.SHIPMENT_PENDING; // Disesuaikan dengan enum ParcelSystemStatus
            case SHIPMENT_PROCESSING:
                return ParcelSystemStatus.SHIPMENT_PROCESSING;
            case SHIPMENT_AWAITING_COURIER:
                return ParcelSystemStatus.SHIPMENT_AWAITING_COURIER;
            case SHIPMENT_SHIPPED:
                return ParcelSystemStatus.SHIPMENT_SHIPPED;
            case SHIPMENT_ARRIVED:
                return ParcelSystemStatus.SHIPMENT_ARRIVED;
            case SHIPMENT_FAILED:
                return ParcelSystemStatus.SHIPMENT_FAILED;
            default:
                throw new IllegalArgumentException("Status pengiriman tidak dikenal: " + shipmentStatus);
        }
    }
}
