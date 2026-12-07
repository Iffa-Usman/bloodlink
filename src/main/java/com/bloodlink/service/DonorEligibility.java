package com.bloodlink.service;

import com.bloodlink.exception.BusinessRuleException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Decides whether a donor has waited long enough since the last donation. */
public final class DonorEligibility {

    private DonorEligibility() {
    }

    public static boolean isEligible(LocalDate lastDonation, LocalDate today, int gapDays) {
        if (today == null) {
            throw new BusinessRuleException("Today's date is required.");
        }
        if (gapDays < 0) {
            throw new BusinessRuleException("The donation gap must be zero or more days.");
        }
        if (lastDonation == null) {
            return true;
        }
        return ChronoUnit.DAYS.between(lastDonation, today) >= gapDays;
    }

    /** The first day the donor may donate again, or null when they can donate today. */
    public static LocalDate nextEligibleDate(LocalDate lastDonation, LocalDate today, int gapDays) {
        if (isEligible(lastDonation, today, gapDays)) {
            return null;
        }
        return lastDonation.plusDays(gapDays);
    }
}
