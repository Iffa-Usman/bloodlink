package com.bloodlink.web;

import com.bloodlink.dto.ProfileForm;
import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.model.Donor;
import com.bloodlink.repository.BloodRequestRepository;
import com.bloodlink.repository.DonationRepository;
import com.bloodlink.service.AccountService;
import com.bloodlink.service.AlertService;
import com.bloodlink.service.CurrentUser;
import com.bloodlink.service.DonationService;
import com.bloodlink.service.DonorEligibility;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/donor")
public class DonorController {

    private final CurrentUser currentUser;
    private final AccountService accounts;
    private final DonationService donations;
    private final AlertService alerts;
    private final BloodRequestRepository requests;
    private final DonationRepository donationRepository;
    private final int gapDays;

    public DonorController(CurrentUser currentUser, AccountService accounts, DonationService donations,
                           AlertService alerts, BloodRequestRepository requests,
                           DonationRepository donationRepository,
                           @Value("${app.donation.gap-days:90}") int gapDays) {
        this.currentUser = currentUser;
        this.accounts = accounts;
        this.donations = donations;
        this.alerts = alerts;
        this.requests = requests;
        this.donationRepository = donationRepository;
        this.gapDays = gapDays;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Donor donor = currentUser.requireDonor();
        LocalDate today = LocalDate.now();
        model.addAttribute("donor", donor);
        model.addAttribute("eligible", DonorEligibility.isEligible(donor.getLastDonationDate(), today, gapDays));
        model.addAttribute("nextEligible", DonorEligibility.nextEligibleDate(donor.getLastDonationDate(), today, gapDays));
        model.addAttribute("openRequests", donations.openRequestsFor(donor));
        model.addAttribute("notifications", alerts.latest(donor.getId(), 10));
        model.addAttribute("donations", donationRepository.findByDonorId(donor.getId()));
        return "donor/dashboard";
    }

    @GetMapping("/profile")
    public String profileForm(Model model) {
        Donor donor = currentUser.requireDonor();
        model.addAttribute("donor", donor);
        if (!model.containsAttribute("form")) {
            ProfileForm form = new ProfileForm();
            form.setPhone(donor.getPhone());
            form.setCity(donor.getCity());
            form.setArea(donor.getArea());
            form.setLatitude(donor.getLatitude());
            form.setLongitude(donor.getLongitude());
            model.addAttribute("form", form);
        }
        return "donor/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("form") ProfileForm form, BindingResult binding,
                                Model model, RedirectAttributes redirect) {
        Donor donor = currentUser.requireDonor();
        model.addAttribute("donor", donor);
        if (binding.hasErrors()) {
            return "donor/profile";
        }
        try {
            accounts.updateProfile(donor, form);
        } catch (BusinessRuleException ex) {
            model.addAttribute("error", ex.getMessage());
            return "donor/profile";
        }
        redirect.addFlashAttribute("success", "Profile updated.");
        return "redirect:/donor/dashboard";
    }

    @PostMapping("/availability")
    public String toggleAvailability(RedirectAttributes redirect) {
        try {
            accounts.toggleAvailability(currentUser.requireDonor());
            redirect.addFlashAttribute("success", "Availability updated.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/donor/dashboard";
    }

    @PostMapping("/pledge/{requestId}")
    public String pledge(@PathVariable Long requestId, RedirectAttributes redirect) {
        try {
            donations.pledge(currentUser.requireDonor(), requestId);
            redirect.addFlashAttribute("success", "Pledge recorded. Thank you.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/donor/dashboard";
    }

    @PostMapping("/pledges/{donationId}/cancel")
    public String cancel(@PathVariable Long donationId, RedirectAttributes redirect) {
        try {
            donations.cancel(currentUser.requireDonor(), donationId);
            redirect.addFlashAttribute("success", "Pledge cancelled.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/donor/dashboard";
    }

    @PostMapping("/notifications/read")
    public String markRead(RedirectAttributes redirect) {
        try {
            alerts.markAllSeen(currentUser.requireDonor().getId());
            redirect.addFlashAttribute("success", "Notifications marked as seen.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/donor/dashboard";
    }
}
