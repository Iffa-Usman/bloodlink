package com.bloodlink.model;

/** How quickly a hospital needs the blood, and how far the search reaches. */
public enum Urgency {
    NORMAL(15, 1),
    URGENT(40, 2),
    CRITICAL(80, 4);

    private final int radiusKm;
    private final int expiryDivisor;

    Urgency(int radiusKm, int expiryDivisor) {
        this.radiusKm = radiusKm;
        this.expiryDivisor = expiryDivisor;
    }

    public int getRadiusKm() {
        return radiusKm;
    }

    /**
     * Hours until an approved request of this urgency expires.
     * NORMAL keeps the configured hours. URGENT uses half, CRITICAL a quarter, and never less than 1.
     */
    public int expiryHours(int normalHours) {
        if (normalHours < 1) {
            throw new IllegalArgumentException("Normal expiry must be at least 1 hour.");
        }
        return Math.max(1, normalHours / expiryDivisor);
    }

    public String getLabel() {
        String title = name().charAt(0) + name().substring(1).toLowerCase();
        return title + " — donors within " + radiusKm + " km";
    }
}
