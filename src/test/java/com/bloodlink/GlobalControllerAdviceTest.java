package com.bloodlink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.bloodlink.model.Donor;
import com.bloodlink.repository.NotificationRepository;
import com.bloodlink.service.CurrentUser;
import com.bloodlink.web.GlobalControllerAdvice;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GlobalControllerAdviceTest {

    @Mock
    private CurrentUser currentUser;
    @Mock
    private NotificationRepository notifications;

    private GlobalControllerAdvice advice;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        advice = new GlobalControllerAdvice(currentUser, notifications);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void anAnonymousVisitorHasNoRoleAndNoUnreadAlerts() {
        assertFalse(advice.loggedIn());
        assertNull(advice.currentRole());
        assertEquals(0L, advice.unreadCount());
        verifyNoInteractions(currentUser, notifications);
    }

    @Test
    void aDonorSeesTheirUnseenAlertCount() {
        logIn("ROLE_DONOR");
        Donor donor = new Donor();
        donor.setId(3L);
        when(currentUser.requireDonor()).thenReturn(donor);
        when(notifications.countUnseen(3L)).thenReturn(2L);

        assertTrue(advice.loggedIn());
        assertEquals("DONOR", advice.currentRole());
        assertEquals(2L, advice.unreadCount());
    }

    @Test
    void aHospitalHasNoUnreadCount() {
        logIn("ROLE_HOSPITAL");

        assertEquals("HOSPITAL", advice.currentRole());
        assertEquals(0L, advice.unreadCount());
        verifyNoInteractions(notifications);
    }

    @Test
    void aDatabaseProblemDoesNotBreakThePage() {
        logIn("ROLE_DONOR");
        when(currentUser.requireDonor()).thenThrow(new IllegalStateException("database is down"));

        assertEquals(0L, advice.unreadCount());
    }

    private void logIn(String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "someone@bloodlink.test", "password", List.of(new SimpleGrantedAuthority(role))));
    }
}
