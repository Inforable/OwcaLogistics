package com.owca.logistics.model;

import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
@JsonTypeName("international")
public class InternationalShipment extends Shipment {
    
    @JsonProperty("customsData")
    private CustomsData customsData;

    // ✅ Default constructor for Jackson/JAXB
    public InternationalShipment() {
        super();
    }

    // ✅ Constructor for creating new international shipment (includes noResi)
    public InternationalShipment(String shipmentID, String noResi, String destAddress,
                                String sender, String senderTelephone, String receiver, String receiverTelephone,
                                CustomsData customsData) {
        super(shipmentID, noResi, destAddress, ShipmentType.INTERNATIONAL,
              sender, senderTelephone, receiver, receiverTelephone);
        
        if (customsData == null) {
            throw new IllegalArgumentException("CustomsData tidak boleh null untuk pengiriman internasional.");
        }
        this.customsData = customsData;
    }

    // ✅ Constructor without customs data (will be set later)
    public InternationalShipment(String shipmentID, String noResi, String destAddress,
                                String sender, String senderTelephone, String receiver, String receiverTelephone) {
        super(shipmentID, noResi, destAddress, ShipmentType.INTERNATIONAL,
              sender, senderTelephone, receiver, receiverTelephone);
        this.customsData = null; // Will be set later
    }

    // ✅ Constructor for data store reconstitution (includes noResi)
    public InternationalShipment(String shipmentID, String noResi, String destAddress, ShipmentType type, ShipmentStatus status,
                                LocalDateTime createdDate, LocalDateTime latestUpdatedDate, List<ShipmentLog> log,
                                String sender, String senderTelephone, String receiver, String receiverTelephone,
                                List<Parcel> itemList, String assignedCourierId,
                                CustomsData customsData) {
        super(shipmentID, noResi, destAddress, (type != null ? type : ShipmentType.INTERNATIONAL), status, 
              createdDate, latestUpdatedDate, log, sender, senderTelephone, receiver, receiverTelephone, 
              itemList, assignedCourierId);
        
        this.customsData = customsData; // Bisa null jika dimuat dari data lama
        
        // Ensure type is always INTERNATIONAL
        if (this.type != ShipmentType.INTERNATIONAL) {
            System.err.println("Peringatan: InternationalShipment dibuat dengan tipe " + this.type + ". Diubah menjadi INTERNATIONAL.");
            this.type = ShipmentType.INTERNATIONAL;
        }
    }

    // ✅ Getter and setter for customs data
    @JsonProperty("customsData")
    public CustomsData getCustomsData() {
        return customsData;
    }

    @JsonProperty("customsData")
    public void setCustomsData(CustomsData customsData) {
        if (this.type != ShipmentType.INTERNATIONAL && customsData != null) {
            throw new IllegalStateException("CustomsData hanya bisa diatur untuk pengiriman internasional.");
        }
        this.customsData = customsData;
        this.latestUpdatedDate = LocalDateTime.now();
    }

    /**
     * Get shipment type (always INTERNATIONAL)
     */
    @Override
    public ShipmentType getType() {
        return ShipmentType.INTERNATIONAL;
    }

    /**
     * Ensure type cannot be changed from INTERNATIONAL
     */
    @Override
    public void setType(ShipmentType type) {
        if (type != ShipmentType.INTERNATIONAL) {
            System.err.println("Peringatan: Mencoba mengubah tipe InternationalShipment menjadi " + type + ". Tetap INTERNATIONAL.");
        }
        super.setType(ShipmentType.INTERNATIONAL);
    }

    /**
     * ✅ Check if customs data exists (simplified version)
     */
    public boolean hasCompleteCustomsData() {
        return customsData != null;
    }

    @Override
    public String toString() {
        return String.format("InternationalShipment{shipmentID='%s', noResi='%s', status=%s, sender='%s', receiver='%s', hasCustomsData=%s}", 
                           getShipmentID(), getNoResi(), getStatus(), getSender(), getReceiver(), (customsData != null));
    }
}