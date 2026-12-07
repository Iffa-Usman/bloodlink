package com.bloodlink.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The eight ABO and Rh groups.
 * A donor can give blood only when the recipient already carries every antigen
 * the donor carries (A, B, and Rh). O- has none, so it can give to everyone.
 * AB+ has all of them, so it can receive from everyone.
 */
public enum BloodGroup {
    A_POS("A+", true, false, true),
    A_NEG("A-", true, false, false),
    B_POS("B+", false, true, true),
    B_NEG("B-", false, true, false),
    AB_POS("AB+", true, true, true),
    AB_NEG("AB-", true, true, false),
    O_POS("O+", false, false, true),
    O_NEG("O-", false, false, false);

    private final String label;
    private final boolean antigenA;
    private final boolean antigenB;
    private final boolean rhPositive;

    BloodGroup(String label, boolean antigenA, boolean antigenB, boolean rhPositive) {
        this.label = label;
        this.antigenA = antigenA;
        this.antigenB = antigenB;
        this.rhPositive = rhPositive;
    }

    public String getLabel() {
        return label;
    }

    public boolean canDonateTo(BloodGroup recipient) {
        if (recipient == null) {
            return false;
        }
        if (antigenA && !recipient.antigenA) {
            return false;
        }
        if (antigenB && !recipient.antigenB) {
            return false;
        }
        if (rhPositive && !recipient.rhPositive) {
            return false;
        }
        return true;
    }

    /** Every group that is allowed to donate to the recipient. */
    public static List<BloodGroup> donorsFor(BloodGroup recipient) {
        List<BloodGroup> compatible = new ArrayList<>();
        for (BloodGroup donor : values()) {
            if (donor.canDonateTo(recipient)) {
                compatible.add(donor);
            }
        }
        return compatible;
    }
}
