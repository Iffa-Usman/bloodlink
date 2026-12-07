package com.bloodlink.dto;

import com.bloodlink.model.BloodGroup;
import com.bloodlink.model.Urgency;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Fields a hospital sends when it posts a blood request. */
public class RequestForm {

    @NotNull(message = "Blood group is required.")
    private BloodGroup bloodGroup;

    @NotNull(message = "Units are required.")
    @Min(value = 1, message = "Units must be between 1 and 10.")
    @Max(value = 10, message = "Units must be between 1 and 10.")
    private Integer units;

    @NotNull(message = "Urgency is required.")
    private Urgency urgency;

    private String area;

    @Size(max = 300, message = "Note must be 300 characters or fewer.")
    private String note;

    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(BloodGroup bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public Integer getUnits() {
        return units;
    }

    public void setUnits(Integer units) {
        this.units = units;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public void setUrgency(Urgency urgency) {
        this.urgency = urgency;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
