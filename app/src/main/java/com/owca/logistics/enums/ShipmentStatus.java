package com.owca.logistics.enums;

/**
 * Enumeration for shipment status
 */
public enum ShipmentStatus {
  SHIPMENT_PENDING("Menunggu Konfirmasi"),      // Sesuai pengiriman "Menunggu Konfirmasi"
  SHIPMENT_PROCESSING("Diproses"),              // Sesuai pengiriman "Diproses"
  SHIPMENT_AWAITING_COURIER("Menunggu Kurir"),  // Sesuai pengiriman "Menunggu Kurir"
  SHIPMENT_SHIPPED("Dikirim"),                  // Sesuai pengiriman "Dikirim"
  SHIPMENT_ARRIVED("Tiba di Tujuan"),           // Sesuai pengiriman "Tiba di Tujuan"
  SHIPMENT_FAILED("Gagal");                     // Sesuai pengiriman "Gagal"

  private final String displayName;

  ShipmentStatus(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}
