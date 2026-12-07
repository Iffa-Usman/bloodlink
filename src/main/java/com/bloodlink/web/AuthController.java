package com.bloodlink.web;

import com.bloodlink.dto.RegistrationForm;
import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AccountService accounts;

    public AuthController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register/donor")
    public String donorForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegistrationForm());
        }
        return "register-donor";
    }

    @PostMapping("/register/donor")
    public String registerDonor(@Validated(RegistrationForm.Donor.class) @ModelAttribute("form") RegistrationForm form,
                                BindingResult binding, Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            return "register-donor";
        }
        try {
            accounts.registerDonor(form);
        } catch (BusinessRuleException ex) {
            model.addAttribute("error", ex.getMessage());
            return "register-donor";
        }
        redirect.addFlashAttribute("success", "Donor account created. Please log in.");
        return "redirect:/login";
    }

    @GetMapping("/register/hospital")
    public String hospitalForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegistrationForm());
        }
        return "register-hospital";
    }

    @PostMapping("/register/hospital")
    public String registerHospital(
            @Validated(RegistrationForm.Hospital.class) @ModelAttribute("form") RegistrationForm form,
            BindingResult binding, Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            return "register-hospital";
        }
        try {
            accounts.registerHospital(form);
        } catch (BusinessRuleException ex) {
            model.addAttribute("error", ex.getMessage());
            return "register-hospital";
        }
        redirect.addFlashAttribute("success", "Hospital account created. An admin must verify it before you can post requests.");
        return "redirect:/login";
    }
}
