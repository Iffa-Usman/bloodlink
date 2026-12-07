package com.bloodlink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.repository.BloodRequestRepository;
import com.bloodlink.repository.DonationRepository;
import com.bloodlink.service.RequestExpiryService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RequestExpiryServiceTest {

    @Mock
    private BloodRequestRepository requests;
    @Mock
    private DonationRepository donations;

    private RequestExpiryService service;

    @BeforeEach
    void setUp() {
        service = new RequestExpiryService(requests, donations);
    }

    @Test
    void expireCancelsPledgesBeforeMarkingRequestsExpired() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 5, 12, 0);
        when(requests.expireApprovedBefore(now)).thenReturn(2);

        assertEquals(2, service.expire(now));

        InOrder order = inOrder(donations, requests);
        order.verify(donations).cancelPledgesOnExpiredRequests(now);
        order.verify(requests).expireApprovedBefore(now);
    }

    @Test
    void expireRejectsAMissingTime() {
        assertThrows(BusinessRuleException.class, () -> service.expire(null));
    }
}
