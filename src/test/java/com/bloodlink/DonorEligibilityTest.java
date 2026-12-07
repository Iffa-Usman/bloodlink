package com.bloodlink;

import com.bloodlink.service.DonorEligibility;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DonorEligibilityTest {

    private final LocalDate today = LocalDate.of(2026, 6, 1);
    private final int gapDays = 90;

    @Test
    void neverDonatedIsEligible() {
        assertTrue(DonorEligibility.isEligible(null, today, gapDays));
        assertNull(DonorEligibility.nextEligibleDate(null, today, gapDays));
    }

    @Test
    void eightyNineDaysIsNotEligible() {
        LocalDate last = today.minusDays(89);
        assertFalse(DonorEligibility.isEligible(last, today, gapDays));
        assertEquals(last.plusDays(gapDays), DonorEligibility.nextEligibleDate(last, today, gapDays));
    }

    @Test
    void ninetyDaysIsEligible() {
        LocalDate last = today.minusDays(90);
        assertTrue(DonorEligibility.isEligible(last, today, gapDays));
        assertNull(DonorEligibility.nextEligibleDate(last, today, gapDays));
    }
}
