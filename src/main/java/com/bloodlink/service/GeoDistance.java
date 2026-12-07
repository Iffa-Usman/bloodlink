package com.bloodlink.service;

/** Straight-line distance on Earth, used to rank the nearest donors. */
public final class GeoDistance {

    private static final double EARTH_KM = 6371.0;

    private GeoDistance() {
    }

    /** Distance in km, or null when any of the four coordinates is missing. */
    public static Double between(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return null;
        }
        return kilometres(lat1, lon1, lat2, lon2);
    }

    public static double kilometres(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return EARTH_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
