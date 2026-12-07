package com.bloodlink.service;

import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.model.BloodRequest;
import com.bloodlink.model.Donor;
import com.bloodlink.model.Notification;
import com.bloodlink.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/** Saves one in-app notification per donor and asks EmailService to send the same text. */
@Service
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);

    private final NotificationRepository notifications;
    private final EmailService emailService;

    public AlertService(NotificationRepository notifications, EmailService emailService) {
        this.notifications = notifications;
        this.emailService = emailService;
    }

    public void alert(List<Donor> donors, BloodRequest request) {
        if (donors == null) {
            throw new BusinessRuleException("The donor list is required.");
        }
        if (request == null || request.getId() == null) {
            throw new BusinessRuleException("A saved blood request is required.");
        }
        if (request.getBloodGroup() == null || request.getCity() == null || request.getCity().isBlank()) {
            throw new BusinessRuleException("The request needs a blood group and a city.");
        }
        String message = buildMessage(request);
        for (Donor donor : donors) {
            if (donor == null || donor.getId() == null) {
                throw new BusinessRuleException("Each matched donor needs an id.");
            }
            String donorMessage = withDistance(message, donor);
            Notification notification = new Notification();
            notification.setDonorId(donor.getId());
            notification.setRequestId(request.getId());
            notification.setMessage(donorMessage);
            notification.setCreatedAt(LocalDateTime.now());
            notification.setSeen(false);
            notifications.insert(notification);

            String email = donor.getUser() == null ? null : donor.getUser().getEmail();
            if (email == null || email.isBlank()) {
                log.warn("Donor {} has no email. The in-app notification was still saved.", donor.getId());
                continue;
            }
            try {
                emailService.send(email, "BloodLink: blood needed near you", donorMessage);
            } catch (BusinessRuleException ex) {
                log.warn("Email not sent for donor {}: {}", donor.getId(), ex.getMessage());
            }
        }
    }

    public List<Notification> latest(Long donorId, int limit) {
        if (donorId == null) {
            throw new BusinessRuleException("A donor id is required.");
        }
        if (limit < 1) {
            throw new BusinessRuleException("Limit must be at least 1.");
        }
        return notifications.findLatestForDonor(donorId, limit);
    }

    public void markAllSeen(Long donorId) {
        if (donorId == null) {
            throw new BusinessRuleException("A donor id is required.");
        }
        notifications.markAllSeen(donorId);
    }

    /** Adds "About 3.6 km from you." when the matching step worked out the distance for this donor. */
    private String withDistance(String message, Donor donor) {
        if (donor.getDistanceKm() == null) {
            return message;
        }
        String full = message + String.format(Locale.ROOT, " About %.1f km from you.", donor.getDistanceKm());
        return full.length() > 500 ? full.substring(0, 500) : full;
    }

    private String buildMessage(BloodRequest request) {
        String hospitalName = "A hospital";
        if (request.getHospital() != null && request.getHospital().getName() != null
                && !request.getHospital().getName().isBlank()) {
            hospitalName = request.getHospital().getName();
        }
        String area = "";
        if (request.getArea() != null && !request.getArea().isBlank()) {
            area = " (" + request.getArea().trim() + ")";
        }
        String message = hospitalName + " needs " + request.getUnitsNeeded() + " unit(s) of "
                + request.getBloodGroup().getLabel() + " in " + request.getCity().trim() + area + ".";
        if (message.length() > 500) {
            return message.substring(0, 500);
        }
        return message;
    }
}
