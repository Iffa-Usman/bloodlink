package com.bloodlink.web;

import com.bloodlink.dto.HospitalLocationForm;
import com.bloodlink.dto.RequestForm;
import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.model.BloodRequest;
import com.bloodlink.model.Hospital;
import com.bloodlink.model.Urgency;
import com.bloodlink.repository.BloodRequestRepository;
import com.bloodlink.repository.DonationRepository;
import com.bloodlink.service.AccountService;
import com.bloodlink.service.CurrentUser;
import com.bloodlink.service.DonationService;
import com.bloodlink.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/hospital")
public class HospitalController {

    private final CurrentUser currentUser;
    private final RequestService requests;
    private final DonationService donations;
    private final BloodRequestRepository requestRepository;
    private final DonationRepository donationRepository;
    private final AccountService accounts;

    public HospitalController(CurrentUser currentUser, RequestService requests, DonationService donations,
                              BloodRequestRepository requestRepository, DonationRepository donationRepository,
                              AccountService accounts) {
        this.currentUser = currentUser;
        this.requests = requests;
        this.donations = donations;
        this.requestRepository = requestRepository;
        this.donationRepository = donationRepository;
        this.accounts = accounts;
    }

    @GetMapping("/location")
    public String locationForm(Model model) {
        Hospital hospital = currentUser.requireHospital();
        model.addAttribute("hospital", hospital);
        if (!model.containsAttribute("form")) {
            HospitalLocationForm form = new HospitalLocationForm();
            form.setLatitude(hospital.getLatitude());
            form.setLongitude(hospital.getLongitude());
            model.addAttribute("form", form);
        }
        return "hospital/location";
    }

    @PostMapping("/location")
    public String updateLocation(@Valid @ModelAttribute("form") HospitalLocationForm form, BindingResult binding,
                                 Model model, RedirectAttributes redirect) {
        Hospital hospital = currentUser.requireHospital();
        model.addAttribute("hospital", hospital);
        if (binding.hasErrors()) {
            return "hospital/location";
        }
        try {
            accounts.updateHospitalLocation(hospital, form);
        } catch (BusinessRuleException ex) {
            model.addAttribute("error", ex.getMessage());
            return "hospital/location";
        }
        redirect.addFlashAttribute("success", "Hospital location updated.");
        return "redirect:/hospital/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Hospital hospital = currentUser.requireHospital();
        model.addAttribute("hospital", hospital);
        model.addAttribute("requests", requestRepository.findByHospitalId(hospital.getId()));
        return "hospital/dashboard";
    }

    @GetMapping("/requests/new")
    public String newRequest(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RequestForm());
        }
        model.addAttribute("urgencies", Urgency.values());
        return "hospital/request-form";
    }

    @PostMapping("/requests")
    public String create(@Valid @ModelAttribute("form") RequestForm form, BindingResult binding, Model model,
                         RedirectAttributes redirect) {
        model.addAttribute("urgencies", Urgency.values());
        if (binding.hasErrors()) {
            return "hospital/request-form";
        }
        try {
            requests.create(currentUser.requireHospital(), form);
        } catch (BusinessRuleException ex) {
            model.addAttribute("error", ex.getMessage());
            return "hospital/request-form";
        }
        redirect.addFlashAttribute("success", "Request submitted and waiting for admin approval.");
        return "redirect:/hospital/dashboard";
    }

    @GetMapping("/requests/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Hospital hospital = currentUser.requireHospital();
        BloodRequest bloodRequest = requests.getForHospital(hospital, id);
        model.addAttribute("bloodRequest", bloodRequest);
        model.addAttribute("donations", donationRepository.findByRequestId(id));
        return "hospital/request-detail";
    }

    @PostMapping("/donations/{id}/confirm")
    public String confirm(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            Long requestId = donations.confirm(currentUser.requireHospital(), id);
            redirect.addFlashAttribute("success", "Donation confirmed.");
            return "redirect:/hospital/requests/" + requestId;
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/hospital/dashboard";
        }
    }

    @PostMapping("/requests/{id}/close")
    public String close(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            requests.close(currentUser.requireHospital(), id);
            redirect.addFlashAttribute("success", "Request closed.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/hospital/dashboard";
    }
}
