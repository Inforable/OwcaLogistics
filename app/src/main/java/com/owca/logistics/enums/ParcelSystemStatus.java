package com.owca.logistics.enums;

public enum ParcelSystemStatus {
  REGISTERED,                 // Terdaftar di sistem, belum masuk pengiriman
  SHIPMENT_PENDING,           // Sesuai pengiriman "Menunggu Konfirmasi"
  SHIPMENT_PROCESSING,        // Sesuai pengiriman "Diproses"
  SHIPMENT_AWAITING_COURIER,  // Sesuai pengiriman "Menunggu Kurir"
  SHIPMENT_SHIPPED,           // Sesuai pengiriman "Dikirim"
  SHIPMENT_ARRIVED,           // Sesuai pengiriman "Tiba di Tujuan"
  SHIPMENT_FAILED             // Sesuai pengiriman "Gagal"
}
