package com.bloodlink.web;

import com.bloodlink.model.DonationStatus;
import com.bloodlink.model.RequestStatus;
import com.bloodlink.model.Role;
import com.bloodlink.repository.BloodRequestRepository;
import com.bloodlink.repository.DonationRepository;
import com.bloodlink.repository.DonorRepository;
import com.bloodlink.service.CurrentUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final DonorRepository donors;
    private final BloodRequestRepository requests;
    private final DonationRepository donations;
    private final CurrentUser currentUser;

    public HomeController(DonorRepository donors, BloodRequestRepository requests, DonationRepository donations,
                          CurrentUser currentUser) {
        this.donors = donors;
        this.requests = requests;
        this.donations = donations;
        this.currentUser = currentUser;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("donorCount", donors.count());
        model.addAttribute("openCount", requests.countByStatus(RequestStatus.APPROVED));
        model.addAttribute("donationCount", donations.countByStatus(DonationStatus.COMPLETED));
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        Role role = currentUser.requireUser().getRole();
        if (role == Role.DONOR) {
            return "redirect:/donor/dashboard";
        }
        if (role == Role.HOSPITAL) {
            return "redirect:/hospital/dashboard";
        }
        return "redirect:/admin/dashboard";
    }
}
