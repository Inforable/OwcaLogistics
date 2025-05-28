package com.owca.logistics.model;

import java.time.LocalDateTime;
import java.util.List;

import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class DomesticShipment extends Shipment {
  public DomesticShipment(String shipmentID, String destAddress, ShipmentType type,
                  String sender, String senderTelephone, String receiver, String receiverTelephone){
    super(shipmentID, destAddress, type, sender, senderTelephone, receiver, receiverTelephone);
  }

  public DomesticShipment(String shipmentID, String destAddress, ShipmentType type, ShipmentStatus status,
                  LocalDateTime createdDate, LocalDateTime latestUpdatedDate, List<ShipmentLog> log,
                  String sender, String senderTelephone, String receiver, String receiverTelephone,
                  List<Parcel> itemList){
    super(shipmentID, destAddress, type, status, createdDate, latestUpdatedDate, log,
    sender, senderTelephone, receiver, receiverTelephone, itemList);
  }
}