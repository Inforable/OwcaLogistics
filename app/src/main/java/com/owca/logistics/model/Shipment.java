package com.owca.logistics.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.owca.logistics.enums.ShipmentType;
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ParcelSystemStatus;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "shipmentConcreteType"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = DomesticShipment.class, name = "domestic"),
    @JsonSubTypes.Type(value = InternationalShipment.class, name = "international")
})
public abstract class Shipment {
    @JsonProperty("shipmentID")
    protected String shipmentID;
    
    @JsonProperty("noResi")
    protected String noResi;
    
    @JsonProperty("destAddress")
    protected String destAddress;
    
    @JsonProperty("type")
    protected ShipmentType type;
    
    @JsonProperty("status")
    protected ShipmentStatus status;
    
    @JsonProperty("createdDate")
    protected LocalDateTime createdDate;
    
    @JsonProperty("latestUpdatedDate")
    protected LocalDateTime latestUpdatedDate;
    
    @JsonProperty("log")
    protected List<ShipmentLog> log;
    
    @JsonProperty("sender")
    protected String sender;
    
    @JsonProperty("senderTelephone")
    protected String senderTelephone;
    
    @JsonProperty("receiver")
    protected String receiver;
    
    @JsonProperty("receiverTelephone")
    protected String receiverTelephone;
    
    @JsonProperty("itemList")
    protected List<Parcel> itemList;
    
    @JsonProperty("assignedCourierId")
    protected String assignedCourierId;

    // ✅ Default constructor for Jackson/JAXB
    public Shipment() {
        this.log = new ArrayList<>();
        this.itemList = new ArrayList<>();
    }

    /**
     * Constructor for creating a new shipment with initial values.
     * assignedCourierId defaults to null.
     */
    public Shipment(String shipmentID, String noResi, String destAddress, ShipmentType type,
                    String sender, String senderTelephone, String receiver, String receiverTelephone) {
        
        // Validation
        if (shipmentID == null || shipmentID.trim().isEmpty()) {
            throw new IllegalArgumentException("Shipment ID tidak boleh kosong.");
        }
        if (noResi == null || noResi.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor resi tidak boleh kosong.");
        }
        if (destAddress == null || destAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination address tidak boleh kosong.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Shipment type tidak boleh kosong.");
        }
        if (sender == null || sender.trim().isEmpty()) {
            throw new IllegalArgumentException("Sender tidak boleh kosong.");
        }
        if (receiver == null || receiver.trim().isEmpty()) {
            throw new IllegalArgumentException("Receiver tidak boleh kosong.");
        }

        // Set values
        this.shipmentID = shipmentID;
        this.noResi = noResi;
        this.destAddress = destAddress;
        this.type = type;
        this.sender = sender;
        this.senderTelephone = senderTelephone;
        this.receiver = receiver;
        this.receiverTelephone = receiverTelephone;
        
        // Set default values
        this.status = ShipmentStatus.SHIPMENT_PENDING;
        this.createdDate = LocalDateTime.now();
        this.latestUpdatedDate = LocalDateTime.now();
        this.log = new ArrayList<>();
        this.itemList = new ArrayList<>();
        this.assignedCourierId = null;
        
        // Add initial log entry
        addLogEntry(ShipmentStatus.SHIPMENT_PENDING, "Pengiriman dibuat dan menunggu konfirmasi.");
    }

    /**
     * ✅ Constructor for reconstituting a Shipment object from a data store.
     * Includes assignedCourierId and noResi.
     */
    public Shipment(String shipmentID, String noResi, String destAddress, ShipmentType type, ShipmentStatus status,
                    LocalDateTime createdDate, LocalDateTime latestUpdatedDate, List<ShipmentLog> log,
                    String sender, String senderTelephone, String receiver, String receiverTelephone,
                    List<Parcel> itemList, String assignedCourierId) {
        this.shipmentID = shipmentID;
        this.noResi = noResi;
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

    /**
     * ✅ Add log entry method
     */
    public void addLogEntry(ShipmentStatus status, String message) {
        if (this.log == null) {
            this.log = new ArrayList<>();
        }
        
        ShipmentLog logEntry = new ShipmentLog(LocalDateTime.now(), status, message);
        this.log.add(logEntry);
        
        // Update shipment status and timestamp
        this.status = status;
        this.latestUpdatedDate = LocalDateTime.now();
    }

    /**
     * ✅ Update shipment status with automatic logging
     */
    public void updateStatus(ShipmentStatus newStatus, String message) {
        addLogEntry(newStatus, message);
    }

    // ✅ Getters and Setters with @JsonProperty annotations

    @JsonProperty("shipmentConcreteType")
    public String getShipmentConcreteType() {
        if (this instanceof DomesticShipment) return "domestic";
        if (this instanceof InternationalShipment) return "international";
        return null;
    }

    @JsonProperty("shipmentID")
    public String getShipmentID() {
        return shipmentID;
    }

    @JsonProperty("shipmentID")
    public void setShipmentID(String shipmentID) {
        this.shipmentID = shipmentID;
    }

    @JsonProperty("noResi")
    public String getNoResi() {
        return noResi;
    }

    @JsonProperty("noResi")
    public void setNoResi(String noResi) {
        this.noResi = noResi;
    }

    @JsonProperty("destAddress")
    public String getDestAddress() {
        return destAddress;
    }

    @JsonProperty("destAddress")
    public void setDestAddress(String destAddress) {
        this.destAddress = destAddress;
    }

    @JsonProperty("type")
    public ShipmentType getType() {
        return type;
    }

    @JsonProperty("type")
    public void setType(ShipmentType type) {
        this.type = type;
    }

    @JsonProperty("status")
    public ShipmentStatus getStatus() {
        return status;
    }

    @JsonProperty("status")
    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    @JsonProperty("createdDate")
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    @JsonProperty("createdDate")
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    @JsonProperty("latestUpdatedDate")
    public LocalDateTime getLatestUpdatedDate() {
        return latestUpdatedDate;
    }

    @JsonProperty("latestUpdatedDate")
    public void setLatestUpdatedDate(LocalDateTime latestUpdatedDate) {
        this.latestUpdatedDate = latestUpdatedDate;
    }

    @JsonProperty("log")
    public List<ShipmentLog> getLog() {
        return log;
    }

    @JsonProperty("log")
    public void setLog(List<ShipmentLog> log) {
        this.log = log;
    }

    @JsonProperty("sender")
    public String getSender() {
        return sender;
    }

    @JsonProperty("sender")
    public void setSender(String sender) {
        this.sender = sender;
    }

    @JsonProperty("senderTelephone")
    public String getSenderTelephone() {
        return senderTelephone;
    }

    @JsonProperty("senderTelephone")
    public void setSenderTelephone(String senderTelephone) {
        this.senderTelephone = senderTelephone;
    }

    @JsonProperty("receiver")
    public String getReceiver() {
        return receiver;
    }

    @JsonProperty("receiver")
    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    @JsonProperty("receiverTelephone")
    public String getReceiverTelephone() {
        return receiverTelephone;
    }

    @JsonProperty("receiverTelephone")
    public void setReceiverTelephone(String receiverTelephone) {
        this.receiverTelephone = receiverTelephone;
    }

    @JsonProperty("itemList")
    public List<Parcel> getItemList() {
        return itemList;
    }

    @JsonProperty("itemList")
    public void setItemList(List<Parcel> itemList) {
        this.itemList = itemList;
    }

    @JsonProperty("assignedCourierId")
    public String getAssignedCourierId() {
        return assignedCourierId;
    }

    @JsonProperty("assignedCourierId")
    public void setAssignedCourierId(String assignedCourierId) {
        this.assignedCourierId = assignedCourierId;
    }

    // ✅ Utility methods

    /**
     * Add a parcel to the shipment
     */
    public void addParcel(Parcel parcel) {
        if (this.itemList == null) {
            this.itemList = new ArrayList<>();
        }
        this.itemList.add(parcel);
    }

    /**
     * Remove a parcel from the shipment
     */
    public boolean removeParcel(Parcel parcel) {
        if (this.itemList == null || parcel == null) {
            return false;
        }
        
        boolean removed = this.itemList.remove(parcel);
        if (removed) {
            this.latestUpdatedDate = LocalDateTime.now();
        }
        return removed;
    }

    /**
     * ✅ Remove parcel by ID
     */
    public boolean removeParcelById(String parcelId) {
        if (this.itemList == null || parcelId == null) {
            return false;
        }
        
        boolean removed = this.itemList.removeIf(parcel -> parcelId.equals(parcel.getID()));
        if (removed) {
            this.latestUpdatedDate = LocalDateTime.now();
        }
        return removed;
    }

    /**
     * Calculate total weight of all parcels
     */
    public double getTotalWeight() {
        if (itemList == null || itemList.isEmpty()) {
            return 0.0;
        }
        return itemList.stream()
                      .mapToDouble(Parcel::getWeight)
                      .sum();
    }

    /**
     * Get the number of parcels in this shipment
     */
    public int getParcelCount() {
        return itemList != null ? itemList.size() : 0;
    }

    /**
     * Check if shipment has an assigned courier
     */
    public boolean hasAssignedCourier() {
        return assignedCourierId != null && !assignedCourierId.trim().isEmpty();
    }

    /**
     * Get the latest log entry
     */
    public ShipmentLog getLatestLogEntry() {
        if (log == null || log.isEmpty()) {
            return null;
        }
        return log.get(log.size() - 1);
    }

    /**
     * ✅ Clear all parcels from the shipment
     */
    public void clearParcels() {
        if (this.itemList != null && !this.itemList.isEmpty()) {
            this.itemList.clear();
            this.latestUpdatedDate = LocalDateTime.now();
        }
    }

    /**
     * ✅ Map ShipmentStatus to ParcelSystemStatus
     */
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

    @Override
    public String toString() {
        return String.format("Shipment{shipmentID='%s', noResi='%s', status=%s, sender='%s', receiver='%s'}", 
                           shipmentID, noResi, status, sender, receiver);
    }
}
