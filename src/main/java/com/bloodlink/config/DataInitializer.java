package com.bloodlink.config;

import com.bloodlink.model.AppUser;
import com.bloodlink.model.BloodGroup;
import com.bloodlink.model.Donor;
import com.bloodlink.model.Hospital;
import com.bloodlink.model.Role;
import com.bloodlink.repository.DonorRepository;
import com.bloodlink.repository.HospitalRepository;
import com.bloodlink.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** Inserts the demo accounts once, the first time the users table is empty. */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository users;
    private final DonorRepository donors;
    private final HospitalRepository hospitals;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository users, DonorRepository donors, HospitalRepository hospitals,
                           PasswordEncoder passwordEncoder) {
        this.users = users;
        this.donors = donors;
        this.hospitals = hospitals;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) {
            log.info("Users already exist, so demo data was not inserted again.");
            return;
        }
        insertUser("admin@bloodlink.test", "Admin@123", "BloodLink Admin", Role.ADMIN);

        long hospitalUserId = insertUser("hospital@bloodlink.test", "Hospital@123", "Hospital Officer", Role.HOSPITAL);
        Hospital hospital = new Hospital();
        hospital.setUserId(hospitalUserId);
        hospital.setName("Lahore General Hospital");
        hospital.setCity("Lahore");
        hospital.setAddress("1 Mall Road");
        hospital.setPhone("04211122334");
        hospital.setLatitude(31.5497);
        hospital.setLongitude(74.3436);
        hospital.setVerified(true);
        hospitals.insert(hospital);

        seedDonor("donor1@bloodlink.test", "Donor One", BloodGroup.O_NEG, "Gulberg", "03001110001", null);
        seedDonor("donor2@bloodlink.test", "Donor Two", BloodGroup.A_POS, "Gulberg", "03001110002", null);
        seedDonor("donor3@bloodlink.test", "Donor Three", BloodGroup.B_POS, "Johar Town", "03001110003", null);
        // Donated 30 days ago, so this donor is inside the 90-day gap.
        seedDonor("donor4@bloodlink.test", "Donor Four", BloodGroup.O_NEG, "Model Town", "03001110004",
                LocalDate.now().minusDays(30));
        log.info("Inserted demo admin, hospital, and four donors.");
    }

    /** Rough centre of each demo area in Lahore: {latitude, longitude}. */
    private static double[] placeFor(String area) {
        if ("Gulberg".equals(area)) {
            return new double[] {31.5204, 74.3587};
        }
        if ("Johar Town".equals(area)) {
            return new double[] {31.4697, 74.2728};
        }
        if ("Model Town".equals(area)) {
            return new double[] {31.4832, 74.3162};
        }
        return new double[] {31.5497, 74.3436};
    }

    private long insertUser(String email, String rawPassword, String fullName, Role role) {
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName);
        user.setRole(role);
        user.setEnabled(true);
        return users.insert(user);
    }

    private void seedDonor(String email, String fullName, BloodGroup group, String area, String phone,
                           LocalDate lastDonation) {
        long userId = insertUser(email, "Donor@123", fullName, Role.DONOR);
        Donor donor = new Donor();
        donor.setUserId(userId);
        donor.setBloodGroup(group);
        donor.setCity("Lahore");
        donor.setArea(area);
        double[] place = placeFor(area);
        donor.setLatitude(place[0]);
        donor.setLongitude(place[1]);
        donor.setPhone(phone);
        donor.setBirthDate(LocalDate.of(1998, 5, 10));
        donor.setAvailable(true);
        donor.setLastDonationDate(lastDonation);
        donors.insert(donor);
    }
}
