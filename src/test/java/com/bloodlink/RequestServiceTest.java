package com.bloodlink;

import com.bloodlink.dto.RequestForm;
import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.model.BloodGroup;
import com.bloodlink.model.BloodRequest;
import com.bloodlink.model.Hospital;
import com.bloodlink.model.RequestStatus;
import com.bloodlink.model.Urgency;
import com.bloodlink.repository.BloodRequestRepository;
import com.bloodlink.service.AlertService;
import com.bloodlink.service.DonorMatchingService;
import com.bloodlink.service.RequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RequestServiceTest {

    @Mock
    private BloodRequestRepository requestRepository;
    @Mock
    private DonorMatchingService matching;
    @Mock
    private AlertService alerts;

    private RequestService service;

    @BeforeEach
    void setUp() {
        service = new RequestService(requestRepository, matching, alerts, 48);
    }

    @Test
    void createRejectsAnUnverifiedHospital() {
        Hospital hospital = verifiedHospital();
        hospital.setVerified(false);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.create(hospital, validForm(2)));
        assertTrue(ex.getMessage().toLowerCase().contains("verified"));
        verify(requestRepository, never()).insert(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void createRejectsZeroOrElevenUnits() {
        Hospital hospital = verifiedHospital();

        assertThrows(BusinessRuleException.class, () -> service.create(hospital, validForm(0)));
        assertThrows(BusinessRuleException.class, () -> service.create(hospital, validForm(11)));
        verify(requestRepository, never()).insert(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void approveRejectsARequestThatIsNotPending() {
        BloodRequest request = new BloodRequest();
        request.setId(5L);
        request.setStatus(RequestStatus.APPROVED);
        when(requestRepository.findById(5L)).thenReturn(Optional.of(request));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> service.approve(5L));
        assertTrue(ex.getMessage().toLowerCase().contains("pending"));
        verify(matching, never()).findMatches(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void approveSetsAnExpiryTimeFortyEightHoursAhead() {
        BloodRequest request = new BloodRequest();
        request.setId(5L);
        request.setStatus(RequestStatus.PENDING);
        request.setBloodGroup(BloodGroup.A_POS);
        request.setCity("Lahore");
        when(requestRepository.findById(5L)).thenReturn(Optional.of(request));
        when(matching.findMatches(request)).thenReturn(List.of());

        int alerted = service.approve(5L);

        assertEquals(0, alerted);
        verify(requestRepository).updateStatus(5L, RequestStatus.APPROVED);
        ArgumentCaptor<LocalDateTime> captor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(requestRepository).updateExpiresAt(eq(5L), captor.capture());
        assertTrue(captor.getValue().isAfter(LocalDateTime.now().plusHours(47)));
        assertTrue(captor.getValue().isBefore(LocalDateTime.now().plusHours(49)));
        verify(alerts).alert(any(), eq(request));
    }

    @Test
    void anUrgentRequestExpiresAfterTwentyFourHours() {
        LocalDateTime expiry = approveAndCaptureExpiry(Urgency.URGENT);
        assertTrue(expiry.isAfter(LocalDateTime.now().plusHours(23)));
        assertTrue(expiry.isBefore(LocalDateTime.now().plusHours(25)));
    }

    @Test
    void aCriticalRequestExpiresAfterTwelveHours() {
        LocalDateTime expiry = approveAndCaptureExpiry(Urgency.CRITICAL);
        assertTrue(expiry.isAfter(LocalDateTime.now().plusHours(11)));
        assertTrue(expiry.isBefore(LocalDateTime.now().plusHours(13)));
    }

    @Test
    void createCopiesTheHospitalLocationOntoTheRequest() {
        Hospital hospital = verifiedHospital();
        hospital.setLatitude(31.5497);
        hospital.setLongitude(74.3436);
        when(requestRepository.insert(any(BloodRequest.class))).thenReturn(9L);

        BloodRequest created = service.create(hospital, validForm(2));

        assertEquals(31.5497, created.getLatitude());
        assertEquals(74.3436, created.getLongitude());
    }

    @Test
    void constructorRejectsAnExpiryOfZeroHours() {
        assertThrows(IllegalArgumentException.class,
                () -> new RequestService(requestRepository, matching, alerts, 0));
    }

    private LocalDateTime approveAndCaptureExpiry(Urgency urgency) {
        BloodRequest request = new BloodRequest();
        request.setId(5L);
        request.setStatus(RequestStatus.PENDING);
        request.setBloodGroup(BloodGroup.A_POS);
        request.setCity("Lahore");
        request.setUrgency(urgency);
        when(requestRepository.findById(5L)).thenReturn(Optional.of(request));
        when(matching.findMatches(request)).thenReturn(List.of());

        service.approve(5L);

        ArgumentCaptor<LocalDateTime> captor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(requestRepository).updateExpiresAt(eq(5L), captor.capture());
        return captor.getValue();
    }

    private Hospital verifiedHospital() {
        Hospital hospital = new Hospital();
        hospital.setId(1L);
        hospital.setVerified(true);
        hospital.setCity("Lahore");
        return hospital;
    }

    private RequestForm validForm(int units) {
        RequestForm form = new RequestForm();
        form.setBloodGroup(BloodGroup.A_POS);
        form.setUnits(units);
        form.setUrgency(Urgency.URGENT);
        form.setArea("Gulberg");
        form.setNote("Accident ward");
        return form;
    }
}
