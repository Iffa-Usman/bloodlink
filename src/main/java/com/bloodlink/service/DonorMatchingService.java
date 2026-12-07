package com.bloodlink.service;

import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.model.BloodRequest;
import com.bloodlink.model.Donor;
import com.bloodlink.model.Urgency;
import com.bloodlink.repository.DonorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Finds donors who can answer a request.
 * When the request and the donor both have coordinates, the donor must be inside the urgency radius
 * (Normal 15 km, Urgent 40 km, Critical 80 km) and the nearest donor comes first. When either side has
 * no coordinates, the old rule applies: same city, then same area. Ties go to an exact blood-group match.
 */
@Service
public class DonorMatchingService {

    private static final Logger log = LoggerFactory.getLogger(DonorMatchingService.class);

    private final DonorRepository donors;
    private final int gapDays;

    public DonorMatchingService(DonorRepository donors,
                                @Value("${app.donation.gap-days:90}") int gapDays) {
        this.donors = donors;
        this.gapDays = gapDays;
    }

    public List<Donor> findMatches(BloodRequest request) {
        if (request == null) {
            throw new BusinessRuleException("A blood request is required.");
        }
        if (request.getBloodGroup() == null) {
            throw new BusinessRuleException("Blood group is required.");
        }
        if (request.getCity() == null || request.getCity().isBlank()) {
            throw new BusinessRuleException("City is required.");
        }
        LocalDate today = LocalDate.now();
        Urgency urgency = request.getUrgency() == null ? Urgency.NORMAL : request.getUrgency();
        List<Donor> matches = new ArrayList<>();
        for (Donor donor : donors.findAvailable()) {
            if (donor == null || donor.getId() == null || !donor.isAvailable()) {
                continue;
            }
            if (donor.getBloodGroup() == null || !donor.getBloodGroup().canDonateTo(request.getBloodGroup())) {
                continue;
            }
            if (!DonorEligibility.isEligible(donor.getLastDonationDate(), today, gapDays)) {
                continue;
            }
            Double km = GeoDistance.between(donor.getLatitude(), donor.getLongitude(),
                    request.getLatitude(), request.getLongitude());
            if (km != null) {
                if (km > urgency.getRadiusKm()) {
                    continue;
                }
            } else if (donor.getCity() == null || !donor.getCity().equalsIgnoreCase(request.getCity())) {
                // No coordinates on one side, so fall back to the city rule.
                continue;
            }
            donor.setDistanceKm(km);
            matches.add(donor);
        }
        matches.sort(Comparator
                .comparing((Donor donor) -> donor.getDistanceKm() == null)
                .thenComparingDouble(donor -> donor.getDistanceKm() == null ? 0.0 : donor.getDistanceKm())
                .thenComparing(donor -> !sameArea(donor.getArea(), request.getArea()))
                .thenComparing(donor -> donor.getBloodGroup() != request.getBloodGroup()));
        log.info("Request {} ({}) matched {} donor(s) near {}", request.getId(), urgency, matches.size(), request.getCity());
        return matches;
    }

    private boolean sameArea(String donorArea, String requestArea) {
        if (requestArea == null || requestArea.isBlank() || donorArea == null || donorArea.isBlank()) {
            return false;
        }
        return donorArea.trim().equalsIgnoreCase(requestArea.trim());
    }
}
