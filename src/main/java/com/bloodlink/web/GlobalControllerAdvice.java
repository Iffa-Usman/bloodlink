package com.bloodlink.web;

import com.bloodlink.exception.ResourceNotFoundException;
import com.bloodlink.model.BloodGroup;
import com.bloodlink.repository.NotificationRepository;
import com.bloodlink.service.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Data every page can use (bloodGroups, loggedIn, currentRole, unreadCount) and friendly error pages.
 * Pages shown through an exception handler do not receive these model attributes, so templates must
 * treat them as optional.
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    private static final Logger log = LoggerFactory.getLogger(GlobalControllerAdvice.class);

    private final CurrentUser currentUser;
    private final NotificationRepository notifications;

    public GlobalControllerAdvice(CurrentUser currentUser, NotificationRepository notifications) {
        this.currentUser = currentUser;
        this.notifications = notifications;
    }

    @ModelAttribute("bloodGroups")
    public BloodGroup[] bloodGroups() {
        return BloodGroup.values();
    }

    /** True when someone is logged in (not the anonymous visitor). */
    @ModelAttribute("loggedIn")
    public boolean loggedIn() {
        return authentication() != null;
    }

    /** DONOR, HOSPITAL or ADMIN for a logged-in user, otherwise null. */
    @ModelAttribute("currentRole")
    public String currentRole() {
        Authentication auth = authentication();
        if (auth == null) {
            return null;
        }
        for (GrantedAuthority authority : auth.getAuthorities()) {
            String name = authority.getAuthority();
            if (name != null && name.startsWith("ROLE_")) {
                return name.substring("ROLE_".length());
            }
        }
        return null;
    }

    /** Unseen alerts for a logged-in donor. Always 0 for everyone else, and 0 if the lookup fails. */
    @ModelAttribute("unreadCount")
    public long unreadCount() {
        if (!"DONOR".equals(currentRole())) {
            return 0L;
        }
        try {
            return notifications.countUnseen(currentUser.requireDonor().getId());
        } catch (RuntimeException ex) {
            log.warn("Could not count unread alerts: {}", ex.getMessage());
            return 0L;
        }
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "error";
    }

    /** Browsers ask for files such as /favicon.ico. A missing file is a 404, not a server error. */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noResource(NoResourceFoundException ex, Model model) {
        model.addAttribute("message", "That page does not exist.");
        return "error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String unexpected(Exception ex, Model model) throws Exception {
        if (ex instanceof AccessDeniedException) {
            throw ex;
        }
        log.error("Unexpected error", ex);
        model.addAttribute("message", "Something went wrong. Please try again.");
        return "error";
    }

    private Authentication authentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return auth;
    }
}
