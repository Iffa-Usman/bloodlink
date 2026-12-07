package com.bloodlink.dto;

import com.bloodlink.model.BloodGroup;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

/** Form used by both donor and hospital registration. Each page validates its own group. */
public class RegistrationForm {

    /** Fields a donor must fill in. */
    public interface Donor {
    }

    /** Fields a hospital must fill in. */
    public interface Hospital {
    }

    @NotBlank(message = "Full name is required.", groups = {Donor.class, Hospital.class})
    private String fullName;

    @NotBlank(message = "Email is required.", groups = {Donor.class, Hospital.class})
    @Email(message = "Enter a valid email.", groups = {Donor.class, Hospital.class})
    private String email;

    @NotBlank(message = "Password is required.", groups = {Donor.class, Hospital.class})
    private String password;

    @NotBlank(message = "Phone is required.", groups = {Donor.class, Hospital.class})
    @Pattern(regexp = "^[0-9+\\-\\s]{7,15}$", message = "Phone must be 7 to 15 characters: digits, spaces, + or -.",
            groups = {Donor.class, Hospital.class})
    private String phone;

    @NotNull(message = "Blood group is required.", groups = Donor.class)
    private BloodGroup bloodGroup;

    @NotNull(message = "Birth date is required.", groups = Donor.class)
    private LocalDate birthDate;

    @NotBlank(message = "City is required.", groups = {Donor.class, Hospital.class})
    private String city;

    private String area;

    @NotNull(message = "Latitude is required.", groups = {Donor.class, Hospital.class})
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90.", groups = {Donor.class, Hospital.class})
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90.", groups = {Donor.class, Hospital.class})
    private Double latitude;

    @NotNull(message = "Longitude is required.", groups = {Donor.class, Hospital.class})
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180.", groups = {Donor.class, Hospital.class})
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180.", groups = {Donor.class, Hospital.class})
    private Double longitude;

    @NotBlank(message = "Hospital name is required.", groups = Hospital.class)
    private String hospitalName;

    @NotBlank(message = "Address is required.", groups = Hospital.class)
    private String address;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(BloodGroup bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
