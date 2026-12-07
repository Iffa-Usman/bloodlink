package com.bloodlink.web;

import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.model.BloodGroup;
import com.bloodlink.model.DonationStatus;
import com.bloodlink.model.RequestStatus;
import com.bloodlink.repository.BloodRequestRepository;
import com.bloodlink.repository.DonationRepository;
import com.bloodlink.repository.DonorRepository;
import com.bloodlink.repository.HospitalRepository;
import com.bloodlink.service.AccountService;
import com.bloodlink.service.RequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AccountService accounts;
    private final RequestService requests;
    private final HospitalRepository hospitals;
    private final BloodRequestRepository requestRepository;
    private final DonorRepository donors;
    private final DonationRepository donations;

    public AdminController(AccountService accounts, RequestService requests, HospitalRepository hospitals,
                           BloodRequestRepository requestRepository, DonorRepository donors,
                           DonationRepository donations) {
        this.accounts = accounts;
        this.requests = requests;
        this.hospitals = hospitals;
        this.requestRepository = requestRepository;
        this.donors = donors;
        this.donations = donations;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Map<BloodGroup, Long> counts = donors.countByBloodGroup();
        Map<BloodGroup, Long> donorsByGroup = new LinkedHashMap<>();
        for (BloodGroup group : BloodGroup.values()) {
            donorsByGroup.put(group, counts.getOrDefault(group, 0L));
        }
        model.addAttribute("pendingHospitals", hospitals.findUnverified());
        model.addAttribute("pendingRequests", requestRepository.findPendingOldestFirst());
        model.addAttribute("donorCount", donors.count());
        model.addAttribute("approvedCount", requestRepository.countByStatus(RequestStatus.APPROVED));
        model.addAttribute("fulfilledCount", requestRepository.countByStatus(RequestStatus.FULFILLED));
        model.addAttribute("completedDonations", donations.countByStatus(DonationStatus.COMPLETED));
        model.addAttribute("donorsByGroup", donorsByGroup);
        return "admin/dashboard";
    }

    @PostMapping("/hospitals/{id}/verify")
    public String verify(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            accounts.verifyHospital(id);
            redirect.addFlashAttribute("success", "Hospital verified.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/requests/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            int alerted = requests.approve(id);
            if (alerted == 0) {
                redirect.addFlashAttribute("success", "Request approved. Nobody matched yet.");
            } else {
                redirect.addFlashAttribute("success",
                        "Request approved. " + alerted + " donor(s) were alerted.");
            }
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/requests/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            requests.reject(id);
            redirect.addFlashAttribute("success", "Request rejected.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
}
