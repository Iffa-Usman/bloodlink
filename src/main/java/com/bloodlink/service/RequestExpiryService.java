package com.bloodlink.service;

import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.repository.BloodRequestRepository;
import com.bloodlink.repository.DonationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Change request CR-01: approved requests stop accepting pledges once their expiry time has passed. */
@Service
public class RequestExpiryService {

    private static final Logger log = LoggerFactory.getLogger(RequestExpiryService.class);

    private final BloodRequestRepository requests;
    private final DonationRepository donations;

    public RequestExpiryService(BloodRequestRepository requests, DonationRepository donations) {
        this.requests = requests;
        this.donations = donations;
    }

    /** Runs on a timer. The first run waits one minute so the app is fully started. */
    @Scheduled(initialDelay = 60000, fixedDelayString = "${app.request.expiry-check-ms:600000}")
    @Transactional
    public void runScheduled() {
        expire(LocalDateTime.now());
    }

    /**
     * Cancels pledges on requests that have expired, then marks those requests EXPIRED.
     * The order matters: the pledge update looks for requests that are still APPROVED.
     *
     * @return how many requests were expired
     */
    @Transactional
    public int expire(LocalDateTime now) {
        if (now == null) {
            throw new BusinessRuleException("The current time is required.");
        }
        int cancelled = donations.cancelPledgesOnExpiredRequests(now);
        int expired = requests.expireApprovedBefore(now);
        if (expired > 0) {
            log.info("Expired {} request(s) and cancelled {} open pledge(s)", expired, cancelled);
        }
        return expired;
    }
}
