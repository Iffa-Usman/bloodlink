package com.bloodlink.service;

import com.bloodlink.dto.RequestForm;
import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.exception.ResourceNotFoundException;
import com.bloodlink.model.BloodRequest;
import com.bloodlink.model.Donor;
import com.bloodlink.model.Hospital;
import com.bloodlink.model.RequestStatus;
import com.bloodlink.model.Urgency;
import com.bloodlink.repository.BloodRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Creates requests and moves them through approval, rejection, and closing. */
@Service
public class RequestService {

    private static final Logger log = LoggerFactory.getLogger(RequestService.class);

    private final BloodRequestRepository requests;
    private final DonorMatchingService matching;
    private final AlertService alerts;
    private final int expiryHours;

    public RequestService(BloodRequestRepository requests, DonorMatchingService matching, AlertService alerts,
                          @Value("${app.request.expiry-hours:48}") int expiryHours) {
        if (expiryHours < 1) {
            throw new IllegalArgumentException("app.request.expiry-hours must be at least 1.");
        }
        this.requests = requests;
        this.matching = matching;
        this.alerts = alerts;
        this.expiryHours = expiryHours;
    }

    @Transactional
    public BloodRequest create(Hospital hospital, RequestForm form) {
        if (hospital == null || hospital.getId() == null) {
            throw new BusinessRuleException("A hospital is required.");
        }
        if (!hospital.isVerified()) {
            throw new BusinessRuleException("Only a verified hospital can create a blood request.");
        }
        if (hospital.getCity() == null || hospital.getCity().isBlank()) {
            throw new BusinessRuleException("The hospital city is required.");
        }
        if (form == null) {
            throw new BusinessRuleException("Request details are required.");
        }
        if (form.getBloodGroup() == null) {
            throw new BusinessRuleException("Blood group is required.");
        }
        if (form.getUnits() == null || form.getUnits() < 1 || form.getUnits() > 10) {
            throw new BusinessRuleException("Units must be between 1 and 10.");
        }
        if (form.getUrgency() == null) {
            throw new BusinessRuleException("Urgency is required.");
        }
        String note = optional(form.getNote(), 300, "Note must be 300 characters or fewer.");
        String area = optional(form.getArea(), 100, "Area must be 100 characters or fewer.");

        BloodRequest request = new BloodRequest();
        request.setHospitalId(hospital.getId());
        request.setHospital(hospital);
        request.setBloodGroup(form.getBloodGroup());
        request.setUnitsNeeded(form.getUnits());
        request.setUnitsFulfilled(0);
        request.setUrgency(form.getUrgency());
        request.setCity(hospital.getCity().trim());
        request.setArea(area);
        // The request is searched around the hospital, so it starts with the hospital's location.
        request.setLatitude(hospital.getLatitude());
        request.setLongitude(hospital.getLongitude());
        request.setNote(note);
        request.setStatus(RequestStatus.PENDING);
        request.setCreatedAt(LocalDateTime.now());
        long id = requests.insert(request);
        request.setId(id);
        log.info("Hospital {} created pending request {}", hospital.getId(), id);
        return request;
    }

    /** Approves a pending request, alerts matching donors, and returns how many were alerted. */
    @Transactional
    public int approve(Long requestId) {
        BloodRequest request = loadPending(requestId, "Only a pending request can be approved.");
        requests.updateStatus(request.getId(), RequestStatus.APPROVED);
        request.setStatus(RequestStatus.APPROVED);
        // Change request CR-01: an approved request stops accepting pledges after a time that depends on urgency
        // (Normal = expiryHours, Urgent = half, Critical = a quarter, never less than 1 hour).
        Urgency urgency = request.getUrgency() == null ? Urgency.NORMAL : request.getUrgency();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(urgency.expiryHours(expiryHours));
        requests.updateExpiresAt(request.getId(), expiresAt);
        request.setExpiresAt(expiresAt);
        List<Donor> matches = matching.findMatches(request);
        alerts.alert(matches, request);
        log.info("Approved request {} and alerted {} donor(s)", request.getId(), matches.size());
        return matches.size();
    }

    @Transactional
    public void reject(Long requestId) {
        BloodRequest request = loadPending(requestId, "Only a pending request can be rejected.");
        requests.updateStatus(request.getId(), RequestStatus.REJECTED);
        log.info("Rejected request {}", request.getId());
    }

    @Transactional
    public void close(Hospital hospital, Long requestId) {
        BloodRequest request = getForHospital(hospital, requestId);
        if (request.getStatus() != RequestStatus.PENDING && request.getStatus() != RequestStatus.APPROVED) {
            throw new BusinessRuleException("Only a pending or approved request can be closed.");
        }
        requests.updateStatus(request.getId(), RequestStatus.CLOSED);
        log.info("Hospital {} closed request {}", hospital.getId(), request.getId());
    }

    public BloodRequest getForHospital(Hospital hospital, Long requestId) {
        if (hospital == null || hospital.getId() == null) {
            throw new BusinessRuleException("A hospital is required.");
        }
        if (requestId == null) {
            throw new BusinessRuleException("A request id is required.");
        }
        BloodRequest request = requests.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found."));
        if (!hospital.getId().equals(request.getHospitalId())) {
            throw new ResourceNotFoundException("Blood request not found.");
        }
        return request;
    }

    private BloodRequest loadPending(Long requestId, String wrongStatusMessage) {
        if (requestId == null) {
            throw new BusinessRuleException("A request id is required.");
        }
        BloodRequest request = requests.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found."));
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessRuleException(wrongStatusMessage);
        }
        return request;
    }

    private String optional(String value, int maxLength, String tooLongMessage) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessRuleException(tooLongMessage);
        }
        return trimmed;
    }
}
