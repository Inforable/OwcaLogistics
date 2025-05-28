package com.owca.logistics.model;

import com.owca.logistics.enums.ShipmentType;
import com.owca.logistics.enums.ShipmentStatus;
import java.time.LocalDateTime;

import java.util.List;

public class DomesticShipment extends Shipment {
  public DomesticShipment(String shipmentID, String destAddress, ShipmentType type,
                  String sender, String senderTelephone, String receiver, String receiverTelephone){
    super(shipmentID, destAddress, type, sender, senderTelephone, receiver, receiverTelephone);
  }
}