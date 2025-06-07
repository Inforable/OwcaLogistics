package com.owca.logistics.service;

import java.time.LocalDate;
import java.util.List; // Pastikan Enum Gender sudah ada
import java.util.Optional;

import com.owca.logistics.enums.Gender;
import com.owca.logistics.model.Courier;

public interface ICourierService {
  /**
   * Menambahkan kurir baru ke sistem.
   *
   * @param userId        ID unik untuk kurir.
   * @param fullName      Nama lengkap kurir (minimal 3 karakter), digunakan juga untuk login Kurir.
   * @param gender        Jenis kelamin kurir.
   * @param profilPicPath Path ke foto profil kurir (opsional, bisa null atau string kosong).
   * @param birthDate     Tanggal lahir kurir.
   * @return Objek Courier yang berhasil dibuat dan disimpan.
   * @throws IllegalArgumentException jika input tidak valid atau userId/fullName sudah ada.
   */
  Courier addNewCourier(String userId, String fullName, Gender gender, String profilPicPath, LocalDate birthDate);

  /**
   * Memperbarui data kurir yang sudah ada.
   * Hanya field yang tidak null/kosong (untuk String) yang akan dipertimbangkan untuk diubah.
   *
   * @param courierId        ID dari kurir yang akan diperbarui.
   * @param newFullName      Nama lengkap baru (minimal 3 karakter jika diubah).
   * @param newGender        Jenis kelamin baru.
   * @param newProfilPicPath Path foto profil baru.
   * @param newBirthDate     Tanggal lahir baru.
   * @param isActive         Status aktif baru.
   * @return Optional berisi objek Courier yang telah diperbarui jika berhasil, atau Optional.empty() jika kurir tidak ditemukan.
   * @throws IllegalArgumentException jika input tidak valid atau fullName baru sudah digunakan kurir lain.
   */
  Optional<Courier> updateCourier(String courierId, String newFullName, Gender newGender, String newProfilPicPath, LocalDate newBirthDate, Boolean isActive);

  /**
   * Melakukan soft delete pada kurir (mengatur isActive menjadi false).
   *
   * @param courierId ID dari kurir yang akan di-soft-delete.
   * @return true jika berhasil melakukan soft delete, false jika kurir tidak ditemukan atau sudah tidak aktif.
   */
  boolean softDeleteCourier(String courierId);

  /**
   * Mengambil data kurir berdasarkan ID-nya.
   *
   * @param courierId ID kurir.
   * @return Optional berisi objek Courier jika ditemukan, atau Optional.empty() jika tidak.
   */
  Optional<Courier> getCourierById(String courierId);

  /**
   * Mengambil semua kurir yang terdaftar dan aktif.
   * @return List dari semua objek Courier yang aktif.
   */
  List<Courier> getAllActiveCouriers();

  /**
   * Mengambil semua kurir yang terdaftar (aktif maupun tidak aktif).
   * @return List dari semua objek Courier.
   */
  List<Courier> getAllCouriers();

  /**
   * Mencari kurir berdasarkan nama lengkapnya.
   * @param fullname Nama lengkap kurir.
   * @return Optional berisi Courier jika ditemukan, Optional.empty() jika tidak.
   */
  Optional<Courier> findCourierByFullname(String fullname);

  String generateNextCourierId();
}
