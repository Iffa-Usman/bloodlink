package com.bloodlink.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** A donor's pledge, and later the completed donation, for one request. */
public class Donation {

    private Long id;
    private Long donorId;
    private Long requestId;
    private Donor donor;
    private BloodRequest request;
    private DonationStatus status;
    private LocalDateTime pledgedAt;
    private LocalDate completedOn;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDonorId() {
        return donorId;
    }

    public void setDonorId(Long donorId) {
        this.donorId = donorId;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public Donor getDonor() {
        return donor;
    }

    public void setDonor(Donor donor) {
        this.donor = donor;
    }

    public BloodRequest getRequest() {
        return request;
    }

    public void setRequest(BloodRequest request) {
        this.request = request;
    }

    public DonationStatus getStatus() {
        return status;
    }

    public void setStatus(DonationStatus status) {
        this.status = status;
    }

    public LocalDateTime getPledgedAt() {
        return pledgedAt;
    }

    public void setPledgedAt(LocalDateTime pledgedAt) {
        this.pledgedAt = pledgedAt;
    }

    public LocalDate getCompletedOn() {
        return completedOn;
    }

    public void setCompletedOn(LocalDate completedOn) {
        this.completedOn = completedOn;
    }
}
