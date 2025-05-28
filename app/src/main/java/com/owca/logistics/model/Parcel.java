package com.owca.logistics.model;

import com.owca.logistics.enums.ParcelSystemStatus;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class Parcel {
  // cok satuannya gue asumsi aja ya
  private String parcelID;
  private Dimension dimension;
  private float weight; //gram
  private String itemType;
  private ParcelSystemStatus status;

  // Konstruktor untuk parcel baru:
  public Parcel(String ID, Dimension dimension, float weight, String itemType) {
    this(ID, dimension, weight, itemType, ParcelSystemStatus.REGISTERED);
  }

  public Parcel(String ID, Dimension dimension, float weight, String itemType, ParcelSystemStatus status) {
    this.parcelID = ID;
    this.dimension = dimension;
    this.weight = weight;
    this.itemType = itemType;
    this.status = status;
  }

  // Getters
  public String getID() { return parcelID; }
  public Dimension getDimension() { return dimension; }
  public float getWeight() { return weight; }
  public String getItemType() { return itemType; }
  public ParcelSystemStatus getStatus() { return status; }

  // Setters (terutama untuk status yang akan diubah oleh Service)
  public void setID(String ID) { this.parcelID = ID; }
  public void setDimension(Dimension dimension) { this.dimension = dimension; }
  public void setWeight(float weight) { this.weight = weight; }
  public void setItemType(String itemType) { this.itemType = itemType; }
  public void setStatus(ParcelSystemStatus status) { this.status = status; }
}
