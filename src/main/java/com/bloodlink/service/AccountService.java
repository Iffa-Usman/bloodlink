package com.bloodlink.service;

import com.bloodlink.dto.HospitalLocationForm;
import com.bloodlink.dto.ProfileForm;
import com.bloodlink.dto.RegistrationForm;
import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.model.AppUser;
import com.bloodlink.model.Donor;
import com.bloodlink.model.Hospital;
import com.bloodlink.model.Role;
import com.bloodlink.repository.DonorRepository;
import com.bloodlink.repository.HospitalRepository;
import com.bloodlink.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;
import java.util.regex.Pattern;

/** Creates accounts and verifies hospitals. Passwords are stored only as BCrypt hashes. */
@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private static final Pattern PHONE = Pattern.compile("^[0-9+\\-\\s]{7,15}$");

    private final UserRepository users;
    private final DonorRepository donors;
    private final HospitalRepository hospitals;
    private final PasswordEncoder passwordEncoder;

    public AccountService(UserRepository users, DonorRepository donors, HospitalRepository hospitals,
                          PasswordEncoder passwordEncoder) {
        this.users = users;
        this.donors = donors;
        this.hospitals = hospitals;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerDonor(RegistrationForm form) {
        if (form == null) {
            throw new BusinessRuleException("Registration details are required.");
        }
        String fullName = required(form.getFullName(), "Full name is required.", 150);
        String email = normalizeEmail(form.getEmail());
        requirePassword(form.getPassword());
        String phone = requirePhone(form.getPhone());
        if (form.getBloodGroup() == null) {
            throw new BusinessRuleException("Blood group is required.");
        }
        if (form.getBirthDate() == null) {
            throw new BusinessRuleException("Birth date is required.");
        }
        String city = required(form.getCity(), "City is required.", 100);
        requireAge(form.getBirthDate());
        double latitude = requireLatitude(form.getLatitude());
        double longitude = requireLongitude(form.getLongitude());
        String area = optional(form.getArea(), 100, "Area must be 100 characters or fewer.");
        ensureEmailAvailable(email);

        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setFullName(fullName);
        user.setRole(Role.DONOR);
        user.setEnabled(true);
        long userId = insertUser(user);

        Donor donor = new Donor();
        donor.setUserId(userId);
        donor.setBloodGroup(form.getBloodGroup());
        donor.setCity(city);
        donor.setArea(area);
        donor.setLatitude(latitude);
        donor.setLongitude(longitude);
        donor.setPhone(phone);
        donor.setBirthDate(form.getBirthDate());
        donor.setAvailable(true);
        donors.insert(donor);
        log.info("Registered donor {}", email);
    }

    @Transactional
    public void registerHospital(RegistrationForm form) {
        if (form == null) {
            throw new BusinessRuleException("Registration details are required.");
        }
        String fullName = required(form.getFullName(), "Full name is required.", 150);
        String email = normalizeEmail(form.getEmail());
        requirePassword(form.getPassword());
        String phone = requirePhone(form.getPhone());
        String hospitalName = required(form.getHospitalName(), "Hospital name is required.", 200);
        String address = required(form.getAddress(), "Address is required.", 255);
        String city = required(form.getCity(), "City is required.", 100);
        double latitude = requireLatitude(form.getLatitude());
        double longitude = requireLongitude(form.getLongitude());
        ensureEmailAvailable(email);

        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setFullName(fullName);
        user.setRole(Role.HOSPITAL);
        user.setEnabled(true);
        long userId = insertUser(user);

        Hospital hospital = new Hospital();
        hospital.setUserId(userId);
        hospital.setName(hospitalName);
        hospital.setCity(city);
        hospital.setAddress(address);
        hospital.setLatitude(latitude);
        hospital.setLongitude(longitude);
        hospital.setPhone(phone);
        hospital.setVerified(false);
        hospitals.insert(hospital);
        log.info("Registered unverified hospital {}", email);
    }

    public void verifyHospital(Long hospitalId) {
        if (hospitalId == null) {
            throw new BusinessRuleException("A hospital id is required.");
        }
        Hospital hospital = hospitals.findById(hospitalId)
                .orElseThrow(() -> new com.bloodlink.exception.ResourceNotFoundException("Hospital not found."));
        if (hospital.isVerified()) {
            throw new BusinessRuleException("This hospital is already verified.");
        }
        hospitals.setVerified(hospitalId, true);
        log.info("Verified hospital {}", hospitalId);
    }

    public void toggleAvailability(Donor donor) {
        if (donor == null || donor.getId() == null) {
            throw new BusinessRuleException("A donor is required.");
        }
        boolean available = !donor.isAvailable();
        donors.updateAvailable(donor.getId(), available);
        log.info("Donor {} available set to {}", donor.getId(), available);
    }

    /** Lets a donor change phone, city, area and location. Blood group, birth date and email stay as registered. */
    public void updateProfile(Donor donor, ProfileForm form) {
        if (donor == null || donor.getId() == null) {
            throw new BusinessRuleException("A donor is required.");
        }
        if (form == null) {
            throw new BusinessRuleException("Profile details are required.");
        }
        String phone = requirePhone(form.getPhone());
        String city = required(form.getCity(), "City is required.", 100);
        String area = optional(form.getArea(), 100, "Area must be 100 characters or fewer.");
        double latitude = requireLatitude(form.getLatitude());
        double longitude = requireLongitude(form.getLongitude());
        donors.updateProfile(donor.getId(), phone, city, area, latitude, longitude);
        log.info("Donor {} updated their profile", donor.getId());
    }

    /** Lets a hospital correct its location. Its pending and approved requests move with it. */
    @Transactional
    public void updateHospitalLocation(Hospital hospital, HospitalLocationForm form) {
        if (hospital == null || hospital.getId() == null) {
            throw new BusinessRuleException("A hospital is required.");
        }
        if (form == null) {
            throw new BusinessRuleException("Location details are required.");
        }
        double latitude = requireLatitude(form.getLatitude());
        double longitude = requireLongitude(form.getLongitude());
        hospitals.updateLocation(hospital.getId(), latitude, longitude);
        log.info("Hospital {} updated its location", hospital.getId());
    }

    private double requireLatitude(Double value) {
        if (value == null || value.isNaN() || value < -90.0 || value > 90.0) {
            throw new BusinessRuleException("Latitude must be between -90 and 90.");
        }
        return value;
    }

    private double requireLongitude(Double value) {
        if (value == null || value.isNaN() || value < -180.0 || value > 180.0) {
            throw new BusinessRuleException("Longitude must be between -180 and 180.");
        }
        return value;
    }

    private void requireAge(LocalDate birthDate) {
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        if (age < 18 || age > 65) {
            throw new BusinessRuleException("Donor must be between 18 and 65 years old.");
        }
    }

    private void ensureEmailAvailable(String email) {
        if (users.findByEmail(email).isPresent()) {
            throw new BusinessRuleException("An account with this email already exists.");
        }
    }

    private long insertUser(AppUser user) {
        try {
            return users.insert(user);
        } catch (DuplicateKeyException ex) {
            throw new BusinessRuleException("An account with this email already exists.");
        }
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@") || email.length() > 255) {
            throw new BusinessRuleException("A valid email is required.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void requirePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new BusinessRuleException("Password is required.");
        }
    }

    private String requirePhone(String phone) {
        if (phone == null || !PHONE.matcher(phone).matches()) {
            throw new BusinessRuleException("Phone must be 7 to 15 characters: digits, spaces, + or -.");
        }
        return phone.trim();
    }

    private String required(String value, String message, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(message);
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessRuleException(message);
        }
        return trimmed;
    }

    private String optional(String value, int maxLength, String tooLongMessage) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessRuleException(tooLongMessage);
        }
        return trimmed;
    }
}
