package com.bloodlink;

import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.model.BloodGroup;
import com.bloodlink.model.BloodRequest;
import com.bloodlink.model.Donation;
import com.bloodlink.model.DonationStatus;
import com.bloodlink.model.Donor;
import com.bloodlink.model.Hospital;
import com.bloodlink.model.RequestStatus;
import com.bloodlink.repository.BloodRequestRepository;
import com.bloodlink.repository.DonationRepository;
import com.bloodlink.repository.DonorRepository;
import com.bloodlink.service.DonationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DonationServiceTest {

    @Mock
    private DonationRepository donationRepository;
    @Mock
    private BloodRequestRepository requestRepository;
    @Mock
    private DonorRepository donorRepository;

    private DonationService service;

    @BeforeEach
    void setUp() {
        service = new DonationService(donationRepository, requestRepository, donorRepository, 90);
    }

    @Test
    void pledgeRejectsARecentDonor() {
        Donor donor = readyDonor(BloodGroup.O_NEG);
        donor.setLastDonationDate(LocalDate.now().minusDays(89));
        when(requestRepository.findById(4L)).thenReturn(Optional.of(approvedRequest(BloodGroup.A_POS, 8L)));

        assertThrows(BusinessRuleException.class, () -> service.pledge(donor, 4L));
        verify(donationRepository, never()).insert(any());
    }

    @Test
    void pledgeRejectsTheWrongBloodGroup() {
        Donor donor = readyDonor(BloodGroup.A_POS);
        when(requestRepository.findById(4L)).thenReturn(Optional.of(approvedRequest(BloodGroup.B_POS, 8L)));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> service.pledge(donor, 4L));
        assertEquals("Your blood group is not compatible with this request.", ex.getMessage());
    }

    @Test
    void pledgeRejectsAnUnavailableDonor() {
        Donor donor = readyDonor(BloodGroup.O_NEG);
        donor.setAvailable(false);
        when(requestRepository.findById(4L)).thenReturn(Optional.of(approvedRequest(BloodGroup.A_POS, 8L)));

        assertThrows(BusinessRuleException.class, () -> service.pledge(donor, 4L));
        verify(donationRepository, never()).insert(any());
    }

    @Test
    void pledgeRejectsAnUnapprovedRequest() {
        Donor donor = readyDonor(BloodGroup.O_NEG);
        BloodRequest request = approvedRequest(BloodGroup.A_POS, 8L);
        request.setStatus(RequestStatus.PENDING);
        when(requestRepository.findById(4L)).thenReturn(Optional.of(request));

        assertThrows(BusinessRuleException.class, () -> service.pledge(donor, 4L));
        verify(donationRepository, never()).insert(any());
    }

    @Test
    void pledgeTurnsADuplicateKeyIntoABusinessRule() {
        Donor donor = readyDonor(BloodGroup.O_NEG);
        when(requestRepository.findById(4L)).thenReturn(Optional.of(approvedRequest(BloodGroup.A_POS, 8L)));
        when(donationRepository.findByDonorAndRequest(3L, 4L)).thenReturn(Optional.empty());
        when(donationRepository.insert(any(Donation.class))).thenThrow(new DuplicateKeyException("duplicate"));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> service.pledge(donor, 4L));
        assertEquals("You have already responded to this request.", ex.getMessage());
    }

    @Test
    void pledgeSucceedsForAValidDonor() {
        Donor donor = readyDonor(BloodGroup.O_NEG);
        when(requestRepository.findById(4L)).thenReturn(Optional.of(approvedRequest(BloodGroup.A_POS, 8L)));
        when(donationRepository.findByDonorAndRequest(3L, 4L)).thenReturn(Optional.empty());
        when(donationRepository.insert(any(Donation.class))).thenReturn(20L);

        service.pledge(donor, 4L);

        ArgumentCaptor<Donation> captor = ArgumentCaptor.forClass(Donation.class);
        verify(donationRepository).insert(captor.capture());
        assertEquals(3L, captor.getValue().getDonorId());
        assertEquals(4L, captor.getValue().getRequestId());
        assertEquals(DonationStatus.PLEDGED, captor.getValue().getStatus());
    }

    @Test
    void pledgeBringsBackACancelledPledge() {
        Donor donor = readyDonor(BloodGroup.O_NEG);
        when(requestRepository.findById(4L)).thenReturn(Optional.of(approvedRequest(BloodGroup.A_POS, 8L)));
        Donation cancelled = new Donation();
        cancelled.setId(20L);
        cancelled.setStatus(DonationStatus.CANCELLED);
        when(donationRepository.findByDonorAndRequest(3L, 4L)).thenReturn(Optional.of(cancelled));

        service.pledge(donor, 4L);

        verify(donationRepository).reactivate(eq(20L), any(LocalDateTime.class));
        verify(donationRepository, never()).insert(any());
    }

    @Test
    void pledgeRejectsAnActivePledgeThatAlreadyExists() {
        Donor donor = readyDonor(BloodGroup.O_NEG);
        when(requestRepository.findById(4L)).thenReturn(Optional.of(approvedRequest(BloodGroup.A_POS, 8L)));
        Donation active = new Donation();
        active.setId(20L);
        active.setStatus(DonationStatus.PLEDGED);
        when(donationRepository.findByDonorAndRequest(3L, 4L)).thenReturn(Optional.of(active));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> service.pledge(donor, 4L));
        assertEquals("You have already responded to this request.", ex.getMessage());
        verify(donationRepository, never()).reactivate(anyLong(), any());
    }

    @Test
    void openRequestsHideIncompatibleAndAlreadyAnsweredRequests() {
        Donor donor = readyDonor(BloodGroup.A_POS);
        donor.setCity("Lahore");
        BloodRequest compatible = openRequest(1L, BloodGroup.A_POS);
        BloodRequest incompatible = openRequest(2L, BloodGroup.B_POS);
        BloodRequest alreadyPledged = openRequest(3L, BloodGroup.AB_POS);
        BloodRequest cancelledBefore = openRequest(4L, BloodGroup.AB_POS);
        when(requestRepository.findApproved())
                .thenReturn(List.of(compatible, incompatible, alreadyPledged, cancelledBefore));
        when(donationRepository.findByDonorId(3L)).thenReturn(List.of(
                donationFor(3L, DonationStatus.PLEDGED),
                donationFor(4L, DonationStatus.CANCELLED)));

        assertEquals(List.of(compatible, cancelledBefore), service.openRequestsFor(donor));
    }

    @Test
    void openRequestsAreFilteredByUrgencyRadiusAndSortedNearestFirst() {
        Donor donor = readyDonor(BloodGroup.A_POS);
        donor.setCity("Lahore");
        donor.setLatitude(31.5204); // Gulberg
        donor.setLongitude(74.3587);
        // 3.6 km away, 27.8 km away with a 15 km radius, 27.8 km away with an 80 km radius
        BloodRequest near = located(openRequest(1L, BloodGroup.A_POS), 31.5497, 74.3436, com.bloodlink.model.Urgency.NORMAL);
        BloodRequest tooFar = located(openRequest(2L, BloodGroup.A_POS), 31.30, 74.35, com.bloodlink.model.Urgency.NORMAL);
        BloodRequest farButCritical = located(openRequest(3L, BloodGroup.A_POS), 31.30, 74.35, com.bloodlink.model.Urgency.CRITICAL);
        when(requestRepository.findApproved()).thenReturn(List.of(farButCritical, tooFar, near));
        when(donationRepository.findByDonorId(3L)).thenReturn(List.of());

        List<BloodRequest> open = service.openRequestsFor(donor);

        assertEquals(List.of(near, farButCritical), open);
        org.junit.jupiter.api.Assertions.assertNotNull(near.getDistanceKm());
        assertTrue(near.getDistanceKm() < farButCritical.getDistanceKm());
    }

    @Test
    void confirmUpdatesTheDonorDateAndFulfilsTheRequest() {
        Donation donation = pledgedDonation(8L, 0, 1);
        when(donationRepository.findById(7L)).thenReturn(Optional.of(donation));
        when(donationRepository.markCompleted(7L, LocalDate.now())).thenReturn(true);
        when(requestRepository.incrementUnitsFulfilled(4L)).thenReturn(true);
    
        Long requestId = service.confirm(hospital(8L), 7L);
    
        assertEquals(4L, requestId);
        verify(donationRepository).markCompleted(7L, LocalDate.now());
        verify(requestRepository).incrementUnitsFulfilled(4L);
        verify(donorRepository).updateLastDonationDate(3L, LocalDate.now());
    }

    @Test
    void confirmRejectsAnotherHospital() {
        when(donationRepository.findById(7L)).thenReturn(Optional.of(pledgedDonation(8L, 0, 1)));

        assertThrows(BusinessRuleException.class, () -> service.confirm(hospital(99L), 7L));
        verify(donorRepository, never()).updateLastDonationDate(anyLong(), any());
        verify(requestRepository, never()).updateStatus(anyLong(), any());
    }

    private BloodRequest openRequest(long id, BloodGroup group) {
        BloodRequest request = approvedRequest(group, 8L);
        request.setId(id);
        request.setCity("Lahore");
        return request;
    }

    private BloodRequest located(BloodRequest request, double latitude, double longitude, com.bloodlink.model.Urgency urgency) {
        request.setLatitude(latitude);
        request.setLongitude(longitude);
        request.setUrgency(urgency);
        return request;
    }

    private Donation donationFor(long requestId, DonationStatus status) {
        Donation donation = new Donation();
        donation.setDonorId(3L);
        donation.setRequestId(requestId);
        donation.setStatus(status);
        return donation;
    }

    private Donor readyDonor(BloodGroup group) {
        Donor donor = new Donor();
        donor.setId(3L);
        donor.setBloodGroup(group);
        donor.setAvailable(true);
        return donor;
    }

    private BloodRequest approvedRequest(BloodGroup group, long hospitalId) {
        BloodRequest request = new BloodRequest();
        request.setId(4L);
        request.setHospitalId(hospitalId);
        request.setBloodGroup(group);
        request.setStatus(RequestStatus.APPROVED);
        request.setUnitsNeeded(1);
        request.setUnitsFulfilled(0);
        return request;
    }

    private Donation pledgedDonation(long hospitalId, int fulfilled, int needed) {
        Donation donation = new Donation();
        donation.setId(7L);
        donation.setDonorId(3L);
        donation.setRequestId(4L);
        donation.setStatus(DonationStatus.PLEDGED);
        BloodRequest request = approvedRequest(BloodGroup.A_POS, hospitalId);
        request.setUnitsFulfilled(fulfilled);
        request.setUnitsNeeded(needed);
        donation.setRequest(request);
        return donation;
    }

    private Hospital hospital(long id) {
        Hospital hospital = new Hospital();
        hospital.setId(id);
        return hospital;
    }
}
