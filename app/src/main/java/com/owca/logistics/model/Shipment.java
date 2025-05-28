package com.owca.logistics.model;

import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for shipments.
 */
public abstract class Shipment {
  protected String shipmentID;
  protected String destAddress;
  protected ShipmentType type;
  protected ShipmentStatus status;
  protected LocalDateTime createdDate;       // Diubah menjadi LocalDateTime
  protected LocalDateTime latestUpdatedDate; // Diubah menjadi LocalDateTime
  protected String sender;
  protected String senderTelephone;
  protected String receiver;
  protected String receiverTelephone;
  protected List<Parcel> itemList;

  /**
   * Default constructor for creating a new shipment with initial values.
   * Assumes the shipment is new, so createdDate and latestUpdatedDate are set to now,
   * and status is set to PENDING.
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
    this.status = ShipmentStatus.SHIPMENT_PENDING; // Status awal default
    this.createdDate = LocalDateTime.now();
    this.latestUpdatedDate = LocalDateTime.now();
    this.itemList = new ArrayList<>(); // Inisialisasi dengan ArrayList
  }

  /**
   * Constructor for reconstituting a Shipment object, for example, when loading from a data store.
   * Allows setting all fields, including persisted timestamps and status.
   */
  public Shipment(String shipmentID, String destAddress, ShipmentType type, ShipmentStatus status,
                  LocalDateTime createdDate, LocalDateTime latestUpdatedDate,
                  String sender, String senderTelephone, String receiver, String receiverTelephone,
                  List<Parcel> itemList) {
    this.shipmentID = shipmentID;
    this.destAddress = destAddress;
    this.type = type;
    this.status = status;
    this.createdDate = createdDate;
    this.latestUpdatedDate = latestUpdatedDate;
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
  public String getSender() { return sender; }
  public String getSenderTelephone() { return senderTelephone; }
  public String getReceiver() { return receiver; }
  public String getReceiverTelephone() { return receiverTelephone; }
  public List<Parcel> getItemList() { return itemList; }

  // Setters
  public void setShipmentID(String shipmentID) { this.shipmentID = shipmentID; }
  public void setDestAddress(String destAddress) { this.destAddress = destAddress; }
  public void setType(ShipmentType type) { this.type = type; }
  public void setStatus(ShipmentStatus status) { this.status = status; }

  // createdDate immutable setelah dibuat, jadi tidak ada setter publik
  // public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
  public void setLatestUpdatedDate(LocalDateTime latestUpdatedDate) { this.latestUpdatedDate = latestUpdatedDate; }
  public void setSender(String sender) { this.sender = sender; }
  public void setSenderTelephone(String senderTelephone) { this.senderTelephone = senderTelephone; }
  public void setReceiver(String receiver) { this.receiver = receiver; }
  public void setReceiverTelephone(String receiverTelephone) { this.receiverTelephone = receiverTelephone; }
  public void setItemList(List<Parcel> itemList) {
    this.itemList = (itemList != null) ? new ArrayList<>(itemList) : new ArrayList<>();
  }

  // Metode utilitas untuk mengelola itemList
  public void addParcel(Parcel parcel) {
    if (parcel != null) {
      this.itemList.add(parcel);
    }
  }

  public void removeParcel(Parcel parcel) {
    this.itemList.remove(parcel);
  }

  public void clearParcels() {
    this.itemList.clear();
  }
}