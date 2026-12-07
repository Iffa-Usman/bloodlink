package com.bloodlink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bloodlink.model.Urgency;
import org.junit.jupiter.api.Test;

class UrgencyTest {

    @Test
    void theSearchRadiusGrowsWithUrgency() {
        assertEquals(15, Urgency.NORMAL.getRadiusKm());
        assertEquals(40, Urgency.URGENT.getRadiusKm());
        assertEquals(80, Urgency.CRITICAL.getRadiusKm());
    }

    @Test
    void theExpiryShrinksWithUrgency() {
        assertEquals(48, Urgency.NORMAL.expiryHours(48));
        assertEquals(24, Urgency.URGENT.expiryHours(48));
        assertEquals(12, Urgency.CRITICAL.expiryHours(48));
    }

    @Test
    void theExpiryIsNeverLessThanOneHour() {
        assertEquals(1, Urgency.CRITICAL.expiryHours(2));
        assertEquals(1, Urgency.URGENT.expiryHours(1));
    }

    @Test
    void anExpiryOfZeroHoursIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Urgency.NORMAL.expiryHours(0));
    }

    @Test
    void theLabelNamesTheRadius() {
        assertTrue(Urgency.URGENT.getLabel().contains("40 km"));
    }
}
