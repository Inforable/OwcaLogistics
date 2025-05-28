package com.owca.logistics.model;

import java.time.LocalDate;

import com.owca.logistics.enums.Gender;
import com.owca.logistics.enums.UserRole;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class Courier extends User {
  private Gender gender;
  private String profilPicPath;
  private LocalDate birthDate;

  public Courier(String userId, String username, String password, String fullName,
                Gender gender, String profilPicPath, LocalDate birthDate) {
    super(userId, username, password, fullName, UserRole.COURIER);
    this.gender = gender;
    this.profilPicPath = profilPicPath;
    this.birthDate = birthDate;
  }

  public Gender getGender() { return gender; }
  public void setGender(Gender gender) { this.gender = gender; }

  public String getProfilPicPath() { return profilPicPath; }
  public void setProfilPicPath(String profilPicPath) { this.profilPicPath = profilPicPath; }

  public LocalDate getBirthDate() { return birthDate; }
  public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
}
