package com.bloodlink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.bloodlink.service.GeoDistance;
import org.junit.jupiter.api.Test;

class GeoDistanceTest {

    @Test
    void theSamePointIsZeroKmAway() {
        assertEquals(0.0, GeoDistance.kilometres(31.5497, 74.3436, 31.5497, 74.3436), 0.0001);
    }

    @Test
    void theDemoHospitalIsAboutThreePointSixKmFromGulberg() {
        assertEquals(3.56, GeoDistance.kilometres(31.5497, 74.3436, 31.5204, 74.3587), 0.05);
    }

    @Test
    void lahoreToKarachiIsAboutAThousandKm() {
        assertEquals(1034.2, GeoDistance.kilometres(31.5497, 74.3436, 24.8607, 67.0011), 1.0);
    }

    @Test
    void theDistanceIsTheSameInBothDirections() {
        double there = GeoDistance.kilometres(31.5497, 74.3436, 31.4697, 74.2728);
        double back = GeoDistance.kilometres(31.4697, 74.2728, 31.5497, 74.3436);
        assertEquals(there, back, 0.0001);
    }

    @Test
    void betweenGivesTheSameAnswerAsKilometres() {
        assertEquals(GeoDistance.kilometres(31.5497, 74.3436, 31.4697, 74.2728),
                GeoDistance.between(31.5497, 74.3436, 31.4697, 74.2728), 0.0001);
    }

    @Test
    void betweenReturnsNullWhenAnyCoordinateIsMissing() {
        assertNull(GeoDistance.between(null, 74.3436, 31.4697, 74.2728));
        assertNull(GeoDistance.between(31.5497, 74.3436, 31.4697, null));
    }
}
