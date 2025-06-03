package com.owca.logistics.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.owca.logistics.enums.Gender;
import com.owca.logistics.enums.UserRole;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("courier")
public class Courier extends User {

    @JsonProperty("gender")
    private Gender gender;
    
    @JsonProperty("birthDate")
    private LocalDate birthDate;
    
    @JsonProperty("profilPicPath")
    private String profilPicPath;

    // Constructors
    public Courier() {
        super();
        setRole(UserRole.COURIER);
    }

    // 4-parameter constructor (existing)
    public Courier(String userID, String fullname, Gender gender, LocalDate birthDate) {
        super(userID, fullname, UserRole.COURIER);
        this.gender = gender;
        this.birthDate = birthDate;
    }

    // ✅ ADD THIS: 5-parameter constructor (matches CourierService)
    public Courier(String userID, String fullname, Gender gender, String profilPicPath, LocalDate birthDate) {
        super(userID, fullname, UserRole.COURIER);
        this.gender = gender;
        this.birthDate = birthDate;
        this.profilPicPath = profilPicPath;
    }

    // Getters and setters with @JsonProperty
    @JsonProperty("gender")
    public Gender getGender() {
        return gender;
    }

    @JsonProperty("gender")
    public void setGender(Gender gender) {
        this.gender = gender;
    }

    @JsonProperty("birthDate")
    public LocalDate getBirthDate() {
        return birthDate;
    }

    @JsonProperty("birthDate")
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    @JsonProperty("profilPicPath")
    public String getProfilPicPath() {
        return profilPicPath;
    }

    @JsonProperty("profilPicPath")
    public void setProfilPicPath(String profilPicPath) {
        this.profilPicPath = profilPicPath;
    }
}