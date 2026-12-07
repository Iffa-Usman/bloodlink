package com.bloodlink.service;

import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.exception.ResourceNotFoundException;
import com.bloodlink.model.BloodRequest;
import com.bloodlink.model.Donation;
import com.bloodlink.model.DonationStatus;
import com.bloodlink.model.Donor;
import com.bloodlink.model.Hospital;
import com.bloodlink.model.RequestStatus;
import com.bloodlink.model.Urgency;
import com.bloodlink.repository.BloodRequestRepository;
import com.bloodlink.repository.DonationRepository;
import com.bloodlink.repository.DonorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Donor pledges and the hospital confirmation that completes a donation. */
@Service
public class DonationService {

    private static final Logger log = LoggerFactory.getLogger(DonationService.class);

    private final DonationRepository donations;
    private final BloodRequestRepository requests;
    private final DonorRepository donors;
    private final int gapDays;

    public DonationService(DonationRepository donations, BloodRequestRepository requests, DonorRepository donors,
                           @Value("${app.donation.gap-days:90}") int gapDays) {
        this.donations = donations;
        this.requests = requests;
        this.donors = donors;
        this.gapDays = gapDays;
    }

    /**
     * Approved requests in the donor's city that this donor can actually answer:
     * the blood group is compatible and the donor has no active pledge or donation for it yet.
     */
    public List<BloodRequest> openRequestsFor(Donor donor) {
        if (donor == null || donor.getId() == null || donor.getBloodGroup() == null) {
            throw new BusinessRuleException("A donor is required.");
        }
        Set<Long> answered = new HashSet<>();
        for (Donation donation : donations.findByDonorId(donor.getId())) {
            if (donation.getStatus() != DonationStatus.CANCELLED) {
                answered.add(donation.getRequestId());
            }
        }
        List<BloodRequest> open = new ArrayList<>();
        for (BloodRequest request : requests.findApproved()) {
            if (!donor.getBloodGroup().canDonateTo(request.getBloodGroup()) || answered.contains(request.getId())) {
                continue;
            }
            Double km = GeoDistance.between(donor.getLatitude(), donor.getLongitude(),
                    request.getLatitude(), request.getLongitude());
            if (km != null) {
                Urgency urgency = request.getUrgency() == null ? Urgency.NORMAL : request.getUrgency();
                if (km > urgency.getRadiusKm()) {
                    continue;
                }
            } else if (donor.getCity() == null || !donor.getCity().equalsIgnoreCase(request.getCity())) {
                // No coordinates on one side, so fall back to the city rule.
                continue;
            }
            request.setDistanceKm(km);
            open.add(request);
        }
        // Nearest first. Requests without a known distance keep their order (newest first) and go last.
        open.sort(Comparator
                .comparing((BloodRequest r) -> r.getDistanceKm() == null)
                .thenComparingDouble(r -> r.getDistanceKm() == null ? 0.0 : r.getDistanceKm()));
        return open;
    }

    @Transactional
    public void pledge(Donor donor, Long requestId) {
        if (donor == null || donor.getId() == null) {
            throw new BusinessRuleException("A donor is required.");
        }
        if (requestId == null) {
            throw new BusinessRuleException("A request id is required.");
        }
        BloodRequest request = requests.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found."));
        if (request.getStatus() != RequestStatus.APPROVED) {
            throw new BusinessRuleException("You can pledge only to an approved request.");
        }
        if (!donor.isAvailable()) {
            throw new BusinessRuleException("You are marked unavailable and cannot pledge.");
        }
        if (!DonorEligibility.isEligible(donor.getLastDonationDate(), LocalDate.now(), gapDays)) {
            throw new BusinessRuleException("You must wait " + gapDays + " days between donations.");
        }
        if (donor.getBloodGroup() == null || !donor.getBloodGroup().canDonateTo(request.getBloodGroup())) {
            throw new BusinessRuleException("Your blood group is not compatible with this request.");
        }
        Optional<Donation> existing = donations.findByDonorAndRequest(donor.getId(), requestId);
        if (existing.isPresent()) {
            if (existing.get().getStatus() != DonationStatus.CANCELLED) {
                throw new BusinessRuleException("You have already responded to this request.");
            }
            // The donor cancelled earlier and has changed their mind, so reuse the same row.
            donations.reactivate(existing.get().getId(), LocalDateTime.now());
            log.info("Donor {} pledged again to request {}", donor.getId(), requestId);
            return;
        }

        Donation donation = new Donation();
        donation.setDonorId(donor.getId());
        donation.setRequestId(requestId);
        donation.setStatus(DonationStatus.PLEDGED);
        donation.setPledgedAt(LocalDateTime.now());
        try {
            donations.insert(donation);
        } catch (DuplicateKeyException ex) {
            throw new BusinessRuleException("You have already responded to this request.");
        }
        log.info("Donor {} pledged to request {}", donor.getId(), requestId);
    }

    /** Confirms a pledge. Returns the request id so the page can redirect back to it. */
    @Transactional
    public Long confirm(Hospital hospital, Long donationId) {
        if (hospital == null || hospital.getId() == null) {
            throw new BusinessRuleException("A hospital is required.");
        }
        if (donationId == null) {
            throw new BusinessRuleException("A donation id is required.");
        }
        Donation donation = donations.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found."));
        BloodRequest request = donation.getRequest();
        if (request == null || request.getId() == null || request.getHospitalId() == null) {
            throw new BusinessRuleException("This donation is not linked to a request.");
        }
        if (!hospital.getId().equals(request.getHospitalId())) {
            throw new BusinessRuleException("You can confirm donations only for your own requests.");
        }
        if (donation.getStatus() != DonationStatus.PLEDGED) {
            throw new BusinessRuleException("Only a pledged donation can be confirmed.");
        }
        if (request.getStatus() != RequestStatus.APPROVED) {
            throw new BusinessRuleException("You can confirm a donation only while the request is approved.");
        }

        LocalDate today = LocalDate.now();

if (!donations.markCompleted(donation.getId(), today)) {
    throw new BusinessRuleException("This donation has already been confirmed or is no longer available.");
}

if (!requests.incrementUnitsFulfilled(request.getId())) {
    throw new BusinessRuleException("This request has already been fulfilled or is no longer available.");
}

donors.updateLastDonationDate(donation.getDonorId(), today);
        log.info("Hospital {} confirmed donation {}", hospital.getId(), donation.getId());
        return request.getId();
    }

    @Transactional
    public void cancel(Donor donor, Long donationId) {
        if (donor == null || donor.getId() == null) {
            throw new BusinessRuleException("A donor is required.");
        }
        if (donationId == null) {
            throw new BusinessRuleException("A donation id is required.");
        }
        Donation donation = donations.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found."));
        if (!donor.getId().equals(donation.getDonorId())) {
            throw new BusinessRuleException("You can cancel only your own pledge.");
        }
        if (donation.getStatus() != DonationStatus.PLEDGED) {
            throw new BusinessRuleException("Only a pledged donation can be cancelled.");
        }
        donations.updateStatus(donation.getId(), DonationStatus.CANCELLED);
        log.info("Donor {} cancelled donation {}", donor.getId(), donation.getId());
    }
}
