package com.owca.logistics.enums;

/**
 * Enumeration for shipment status
 */
public enum ShipmentStatus {
  SHIPMENT_PENDING("PENDING"),      // Sesuai pengiriman "Menunggu Konfirmasi"
  SHIPMENT_PROCESSING("PROCESSING"),              // Sesuai pengiriman "Diproses"
  SHIPMENT_AWAITING_COURIER("AWAITING COURIER"),  // Sesuai pengiriman "Menunggu Kurir"
  SHIPMENT_SHIPPED("SHIPPED"),                  // Sesuai pengiriman "Dikirim"
  SHIPMENT_ARRIVED("ARRIVED"),           // Sesuai pengiriman "Tiba di Tujuan"
  SHIPMENT_FAILED("FAILED");                     // Sesuai pengiriman "Gagal"

  private final String displayName;

  ShipmentStatus(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}
