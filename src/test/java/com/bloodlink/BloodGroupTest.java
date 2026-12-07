package com.bloodlink;

import com.bloodlink.model.BloodGroup;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BloodGroupTest {

    @Test
    void oNegativeCanDonateToEveryGroup() {
        for (BloodGroup recipient : BloodGroup.values()) {
            assertTrue(BloodGroup.O_NEG.canDonateTo(recipient), recipient.getLabel());
        }
    }

    @Test
    void abPositiveCanReceiveFromEveryGroup() {
        for (BloodGroup donor : BloodGroup.values()) {
            assertTrue(donor.canDonateTo(BloodGroup.AB_POS), donor.getLabel());
        }
    }

    @Test
    void rejectsIncompatiblePairs() {
        assertFalse(BloodGroup.A_POS.canDonateTo(BloodGroup.O_POS));
        assertFalse(BloodGroup.B_POS.canDonateTo(BloodGroup.A_POS));
        assertFalse(BloodGroup.AB_NEG.canDonateTo(BloodGroup.A_NEG));
        assertFalse(BloodGroup.O_POS.canDonateTo(BloodGroup.O_NEG));
        assertFalse(BloodGroup.A_NEG.canDonateTo(BloodGroup.B_NEG));
    }

    @Test
    void donorsForANegativeAreANegativeAndONegative() {
        assertEquals(List.of(BloodGroup.A_NEG, BloodGroup.O_NEG), BloodGroup.donorsFor(BloodGroup.A_NEG));
    }

    @Test
    void labelsUsePlusAndMinus() {
        assertEquals("A+", BloodGroup.A_POS.getLabel());
        assertEquals("O-", BloodGroup.O_NEG.getLabel());
        assertEquals("AB+", BloodGroup.AB_POS.getLabel());
    }
}
