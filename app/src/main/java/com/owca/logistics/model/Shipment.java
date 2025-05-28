package com.owca.logistics.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType;

import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Abstract base class for shipments.
 */
@XmlRootElement
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "shipmentConcreteType") // nama field untuk menyimpan info tipe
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

    /**
     * Default constructor for creating a new shipment with initial values.
     */
    public Shipment(String shipmentID, String destAddress, ShipmentType type,
                    String sender, String senderTelephone, String receiver, String receiverTelephone) {
        this.shipmentID = shipmentID;
        this.destAddress = destAddress;
        this.type = type;
        this.sender = sender;
        this.senderTelephone = senderTelephone;
        this.receiver = receiver;
        this.receiverTelephone = receiverTelephone;
        this.itemList = new ArrayList<>();

        // Inisialisasi status, tanggal, dan log awal
        this.createdDate = LocalDateTime.now();
        this.latestUpdatedDate = LocalDateTime.now();
        this.log = new ArrayList<>();
        // Status awal dan log pertama
        updateStatus(ShipmentStatus.SHIPMENT_PENDING, "Pengiriman dibuat dan menunggu konfirmasi.");
    }

    /**
     * Constructor for reconstituting a Shipment object from a data store.
     */
    public Shipment(String shipmentID, String destAddress, ShipmentType type, ShipmentStatus status,
                    LocalDateTime createdDate, LocalDateTime latestUpdatedDate, List<ShipmentLog> log,
                    String sender, String senderTelephone, String receiver, String receiverTelephone,
                    List<Parcel> itemList) {
        this.shipmentID = shipmentID;
        this.destAddress = destAddress;
        this.type = type;
        this.status = status; // <-- Menggunakan status dari parameter
        this.createdDate = createdDate;
        this.latestUpdatedDate = latestUpdatedDate;
        this.log = (log != null) ? new ArrayList<>(log) : new ArrayList<>();
        this.sender = sender;
        this.senderTelephone = senderTelephone;
        this.receiver = receiver;
        this.receiverTelephone = receiverTelephone;
        this.itemList = (itemList != null) ? new ArrayList<>(itemList) : new ArrayList<>();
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
    public List<Parcel> getItemList() { return itemList; }

    // Setters
    public void setShipmentID(String shipmentID) { this.shipmentID = shipmentID; }
    public void setDestAddress(String destAddress) { this.destAddress = destAddress; }
    public void setType(ShipmentType type) { this.type = type; }
    // Setter untuk status terkini akan dikelola oleh metode updateStatus
    // public void setStatus(ShipmentStatus status) { this.status = status; }
    // createdDate sebaiknya immutable
    // public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
    // latestUpdatedDate akan diupdate oleh updateStatus
    // public void setLatestUpdatedDate(LocalDateTime latestUpdatedDate) { this.latestUpdatedDate = latestUpdatedDate; }
    public void setLog(List<ShipmentLog> log) { // <-- Nama setter dikoreksi
        this.log = (log != null) ? new ArrayList<>(log) : new ArrayList<>();
    }
    public void setSender(String sender) { this.sender = sender; }
    public void setSenderTelephone(String senderTelephone) { this.senderTelephone = senderTelephone; }
    public void setReceiver(String receiver) { this.receiver = receiver; }
    public void setReceiverTelephone(String receiverTelephone) { this.receiverTelephone = receiverTelephone; }
    public void setItemList(List<Parcel> itemList) {
        this.itemList = (itemList != null) ? new ArrayList<>(itemList) : new ArrayList<>();
    }

    // Metode untuk memperbarui status dan menambahkan ke log
    public void updateStatus(ShipmentStatus newStatus, String message) {
        this.status = newStatus;
        this.latestUpdatedDate = LocalDateTime.now();
        this.log.add(new ShipmentLog(this.latestUpdatedDate, newStatus, message));
        // Di sini Anda juga akan memperbarui status semua Parcel dalam itemList
        if (this.itemList != null) {
            for (Parcel parcel : this.itemList) {
                // Anda perlu memetakan ShipmentStatus ke ParcelSystemStatus yang sesuai
                // Misalnya, buat metode di ParcelSystemStatus atau utilitas pemetaan
                parcel.setStatus(mapShipmentStatusToParcelStatus(newStatus));
            }
        }
    }
    
    // Metode utilitas untuk mengelola itemList
    public void addParcel(Parcel parcel) {
        if (parcel != null) {
            this.itemList.add(parcel);
            // Saat parsel ditambahkan, statusnya juga harus disesuaikan dengan status pengiriman saat ini
            parcel.setStatus(mapShipmentStatusToParcelStatus(this.status));
        }
    }

    public void removeParcel(Parcel parcel) {
        this.itemList.remove(parcel);
    }

    public void clearParcels() {
        this.itemList.clear();
    }

    private ParcelSystemStatus mapShipmentStatusToParcelStatus(ShipmentStatus shipmentStatus) {
        if (shipmentStatus == null) return ParcelSystemStatus.REGISTERED;
        switch (shipmentStatus) {
            case SHIPMENT_PENDING:
                return ParcelSystemStatus.SHIPMENT_PENDING;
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
                // Sebaiknya tidak pernah terjadi jika semua kasus ditangani
                throw new IllegalArgumentException("Status pengiriman tidak dikenal: " + shipmentStatus);
        }
    }
}