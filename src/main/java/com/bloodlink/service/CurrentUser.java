package com.bloodlink.service;

import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.exception.ResourceNotFoundException;
import com.bloodlink.model.AppUser;
import com.bloodlink.model.Donor;
import com.bloodlink.model.Hospital;
import com.bloodlink.repository.DonorRepository;
import com.bloodlink.repository.HospitalRepository;
import com.bloodlink.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

/** Loads the account that Spring Security just authenticated. */
@Component
public class CurrentUser {

    private final UserRepository users;
    private final DonorRepository donors;
    private final HospitalRepository hospitals;

    public CurrentUser(UserRepository users, DonorRepository donors, HospitalRepository hospitals) {
        this.users = users;
        this.donors = donors;
        this.hospitals = hospitals;
    }

    public AppUser requireUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new BusinessRuleException("Please log in.");
        }
        String email = authentication.getName().toLowerCase(Locale.ROOT);
        return users.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
    }

    public Donor requireDonor() {
        AppUser user = requireUser();
        return donors.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found."));
    }

    public Hospital requireHospital() {
        AppUser user = requireUser();
        return hospitals.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found."));
    }
}
