package com.owca.logistics.model;

import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
@JsonTypeName("domestic")
public class DomesticShipment extends Shipment {

    // ✅ Default constructor for Jackson/JAXB
    public DomesticShipment() {
        super();
    }

    // ✅ Constructor for creating new domestic shipment (includes noResi)
    public DomesticShipment(String shipmentID, String noResi, String destAddress,
                           String sender, String senderTelephone, String receiver, String receiverTelephone) {
        super(shipmentID, noResi, destAddress, ShipmentType.DOMESTIC, // Tipe otomatis DOMESTIC
              sender, senderTelephone, receiver, receiverTelephone);
    }

    // ✅ Constructor for data store reconstitution (includes noResi)
    public DomesticShipment(String shipmentID, String noResi, String destAddress, ShipmentType type, ShipmentStatus status,
                           LocalDateTime createdDate, LocalDateTime latestUpdatedDate, List<ShipmentLog> log,
                           String sender, String senderTelephone, String receiver, String receiverTelephone,
                           List<Parcel> itemList, String assignedCourierId) {
        super(shipmentID, noResi, destAddress, (type != null ? type : ShipmentType.DOMESTIC), status, 
              createdDate, latestUpdatedDate, log, sender, senderTelephone, receiver, receiverTelephone, 
              itemList, assignedCourierId);
        
        // Ensure type is always DOMESTIC
        if (this.type != ShipmentType.DOMESTIC) {
            System.err.println("Peringatan: DomesticShipment dibuat dengan tipe " + this.type + ". Diubah menjadi DOMESTIC.");
            this.type = ShipmentType.DOMESTIC;
        }
    }

    /**
     * Get shipment type (always DOMESTIC)
     */
    @Override
    public ShipmentType getType() {
        return ShipmentType.DOMESTIC;
    }

    /**
     * Ensure type cannot be changed from DOMESTIC
     */
    @Override
    public void setType(ShipmentType type) {
        if (type != ShipmentType.DOMESTIC) {
            System.err.println("Peringatan: Mencoba mengubah tipe DomesticShipment menjadi " + type + ". Tetap DOMESTIC.");
        }
        super.setType(ShipmentType.DOMESTIC);
    }

    @Override
    public String toString() {
        return String.format("DomesticShipment{shipmentID='%s', noResi='%s', status=%s, sender='%s', receiver='%s'}", 
                           getShipmentID(), getNoResi(), getStatus(), getSender(), getReceiver());
    }
}