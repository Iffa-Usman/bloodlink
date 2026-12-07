package com.bloodlink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.bloodlink.model.BloodGroup;
import com.bloodlink.model.BloodRequest;
import com.bloodlink.model.Donor;
import com.bloodlink.model.Urgency;
import com.bloodlink.repository.DonorRepository;
import com.bloodlink.service.DonorMatchingService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DonorMatchingServiceTest {

    // The demo hospital in Lahore, and points at known distances from it (km): Gulberg 3.6, Johar Town 11.1, 27.8 south.
    private static final double HOSPITAL_LAT = 31.5497;
    private static final double HOSPITAL_LON = 74.3436;

    @Mock
    private DonorRepository donorRepository;

    private DonorMatchingService service;

    @BeforeEach
    void setUp() {
        service = new DonorMatchingService(donorRepository, 90);
    }

    // ---- city rule (used when a donor or the request has no coordinates) ----

    @Test
    void recentDonorsAreExcluded() {
        Donor recent = donor(1L, BloodGroup.O_NEG, "Gulberg", LocalDate.now().minusDays(10));
        Donor ready = donor(2L, BloodGroup.O_NEG, "Gulberg", null);
        when(donorRepository.findAvailable()).thenReturn(List.of(recent, ready));

        List<Donor> matches = service.findMatches(request(BloodGroup.A_POS, "Gulberg"));

        assertEquals(List.of(2L), ids(matches));
    }

    @Test
    void sameAreaIsRankedBeforeAnExactBloodGroupElsewhere() {
        Donor exactOtherArea = donor(1L, BloodGroup.A_POS, "Model Town", null);
        Donor compatibleSameArea = donor(2L, BloodGroup.O_NEG, "Gulberg", null);
        when(donorRepository.findAvailable()).thenReturn(List.of(exactOtherArea, compatibleSameArea));

        List<Donor> matches = service.findMatches(request(BloodGroup.A_POS, "Gulberg"));

        assertEquals(List.of(2L, 1L), ids(matches));
    }

    @Test
    void nobodyMatchingReturnsAnEmptyList() {
        Donor wrongGroup = donor(1L, BloodGroup.B_POS, "Gulberg", null);
        when(donorRepository.findAvailable()).thenReturn(List.of(wrongGroup));

        List<Donor> matches = service.findMatches(request(BloodGroup.A_NEG, "Gulberg"));

        assertTrue(matches.isEmpty());
    }

    @Test
    void withoutCoordinatesADonorInAnotherCityIsExcluded() {
        Donor otherCity = donor(1L, BloodGroup.O_NEG, "Saddar", null);
        otherCity.setCity("Karachi");
        when(donorRepository.findAvailable()).thenReturn(List.of(otherCity));

        assertTrue(service.findMatches(request(BloodGroup.A_POS, "Gulberg")).isEmpty());
    }

    // ---- distance rule ----

    @Test
    void theNearestDonorComesFirstAndHasADistance() {
        Donor johar = at(donor(1L, BloodGroup.O_NEG, "Johar Town", null), 31.4697, 74.2728);
        Donor gulberg = at(donor(2L, BloodGroup.O_NEG, "Gulberg", null), 31.5204, 74.3587);
        when(donorRepository.findAvailable()).thenReturn(List.of(johar, gulberg));

        List<Donor> matches = service.findMatches(located(BloodGroup.A_POS, Urgency.NORMAL));

        assertEquals(List.of(2L, 1L), ids(matches));
        assertNotNull(matches.get(0).getDistanceKm());
        assertTrue(matches.get(0).getDistanceKm() < matches.get(1).getDistanceKm());
    }

    @Test
    void theUrgencyRadiusDecidesHowFarTheSearchReaches() {
        Donor farAway = at(donor(1L, BloodGroup.O_NEG, "Kasur Road", null), 31.30, 74.35); // about 27.8 km

        when(donorRepository.findAvailable()).thenReturn(List.of(farAway));
        assertTrue(service.findMatches(located(BloodGroup.A_POS, Urgency.NORMAL)).isEmpty());

        when(donorRepository.findAvailable()).thenReturn(List.of(farAway));
        assertEquals(List.of(1L), ids(service.findMatches(located(BloodGroup.A_POS, Urgency.URGENT))));

        when(donorRepository.findAvailable()).thenReturn(List.of(farAway));
        assertEquals(List.of(1L), ids(service.findMatches(located(BloodGroup.A_POS, Urgency.CRITICAL))));
    }

    @Test
    void aDonorInAnotherCityIsMatchedWhenInsideTheRadius() {
        Donor nearby = at(donor(1L, BloodGroup.O_NEG, "Cantt", null), 31.50, 74.38); // about 6.5 km
        nearby.setCity("Lahore Cantt");
        when(donorRepository.findAvailable()).thenReturn(List.of(nearby));

        assertEquals(List.of(1L), ids(service.findMatches(located(BloodGroup.A_POS, Urgency.NORMAL))));
    }

    @Test
    void aDonorWithoutCoordinatesComesAfterDonorsWithADistance() {
        Donor noPoint = donor(1L, BloodGroup.O_NEG, "Gulberg", null);
        Donor johar = at(donor(2L, BloodGroup.O_NEG, "Johar Town", null), 31.4697, 74.2728);
        when(donorRepository.findAvailable()).thenReturn(List.of(noPoint, johar));

        List<Donor> matches = service.findMatches(located(BloodGroup.A_POS, Urgency.NORMAL));

        assertEquals(List.of(2L, 1L), ids(matches));
        assertNull(matches.get(1).getDistanceKm());
    }

    @Test
    void aTieOnDistanceGoesToTheExactBloodGroup() {
        Donor universal = at(donor(1L, BloodGroup.O_NEG, "Gulberg", null), 31.5204, 74.3587);
        Donor exact = at(donor(2L, BloodGroup.A_POS, "Gulberg", null), 31.5204, 74.3587);
        when(donorRepository.findAvailable()).thenReturn(List.of(universal, exact));

        assertEquals(List.of(2L, 1L), ids(service.findMatches(located(BloodGroup.A_POS, Urgency.NORMAL))));
    }

    // ---- helpers ----

    private List<Long> ids(List<Donor> donors) {
        return donors.stream().map(Donor::getId).toList();
    }

    private Donor at(Donor donor, double latitude, double longitude) {
        donor.setLatitude(latitude);
        donor.setLongitude(longitude);
        return donor;
    }

    private Donor donor(Long id, BloodGroup group, String area, LocalDate lastDonation) {
        Donor donor = new Donor();
        donor.setId(id);
        donor.setBloodGroup(group);
        donor.setCity("Lahore");
        donor.setArea(area);
        donor.setAvailable(true);
        donor.setLastDonationDate(lastDonation);
        return donor;
    }

    private BloodRequest request(BloodGroup group, String area) {
        BloodRequest request = new BloodRequest();
        request.setId(10L);
        request.setBloodGroup(group);
        request.setCity("Lahore");
        request.setArea(area);
        return request;
    }

    private BloodRequest located(BloodGroup group, Urgency urgency) {
        BloodRequest request = request(group, null);
        request.setUrgency(urgency);
        request.setLatitude(HOSPITAL_LAT);
        request.setLongitude(HOSPITAL_LON);
        return request;
    }
}
