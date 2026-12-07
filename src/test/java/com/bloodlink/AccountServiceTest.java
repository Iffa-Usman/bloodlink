package com.bloodlink;

import com.bloodlink.dto.RegistrationForm;
import com.bloodlink.exception.BusinessRuleException;
import com.bloodlink.model.AppUser;
import com.bloodlink.model.BloodGroup;
import com.bloodlink.repository.DonorRepository;
import com.bloodlink.repository.HospitalRepository;
import com.bloodlink.repository.UserRepository;
import com.bloodlink.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private UserRepository users;
    @Mock
    private DonorRepository donors;
    @Mock
    private HospitalRepository hospitals;

    private AccountService service;

    @BeforeEach
    void setUp() {
        service = new AccountService(users, donors, hospitals, new BCryptPasswordEncoder());
    }

    @Test
    void rejectsAge17() {
        RegistrationForm form = validDonor();
        form.setBirthDate(LocalDate.now().minusYears(17));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> service.registerDonor(form));
        assertTrue(ex.getMessage().contains("18"));
    }

    @Test
    void rejectsAge66() {
        RegistrationForm form = validDonor();
        form.setBirthDate(LocalDate.now().minusYears(66));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> service.registerDonor(form));
        assertTrue(ex.getMessage().contains("65"));
    }

    @Test
    void rejectsADuplicateEmail() {
        RegistrationForm form = validDonor();
        when(users.findByEmail("donor@bloodlink.test")).thenReturn(Optional.of(new AppUser()));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> service.registerDonor(form));
        assertTrue(ex.getMessage().toLowerCase().contains("already exists"));
    }

    @Test
    void updateProfileSavesTrimmedValues() {
        com.bloodlink.model.Donor donor = new com.bloodlink.model.Donor();
        donor.setId(3L);
        com.bloodlink.dto.ProfileForm form = new com.bloodlink.dto.ProfileForm();
        form.setPhone("0300 1234567");
        form.setCity(" Karachi ");
        form.setArea("   ");
        form.setLatitude(24.8607);
        form.setLongitude(67.0011);

        service.updateProfile(donor, form);

        org.mockito.Mockito.verify(donors).updateProfile(3L, "0300 1234567", "Karachi", null, 24.8607, 67.0011);
    }

    @Test
    void updateProfileRejectsABadPhoneNumber() {
        com.bloodlink.model.Donor donor = new com.bloodlink.model.Donor();
        donor.setId(3L);
        com.bloodlink.dto.ProfileForm form = new com.bloodlink.dto.ProfileForm();
        form.setPhone("abc");
        form.setCity("Lahore");
        form.setLatitude(31.5);
        form.setLongitude(74.3);

        assertThrows(BusinessRuleException.class, () -> service.updateProfile(donor, form));
        org.mockito.Mockito.verify(donors, org.mockito.Mockito.never())
                .updateProfile(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any(),
                        org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                        org.mockito.ArgumentMatchers.anyDouble(), org.mockito.ArgumentMatchers.anyDouble());
    }

    @Test
    void registerDonorRejectsAMissingLocation() {
        RegistrationForm form = validDonor();
        form.setLatitude(null);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> service.registerDonor(form));
        assertTrue(ex.getMessage().contains("Latitude"));
    }

    @Test
    void registerDonorRejectsALongitudeOutOfRange() {
        RegistrationForm form = validDonor();
        form.setLongitude(181.0);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> service.registerDonor(form));
        assertTrue(ex.getMessage().contains("Longitude"));
    }

    @Test
    void updateProfileRejectsALatitudeOutOfRange() {
        com.bloodlink.model.Donor donor = new com.bloodlink.model.Donor();
        donor.setId(3L);
        com.bloodlink.dto.ProfileForm form = new com.bloodlink.dto.ProfileForm();
        form.setPhone("03001234567");
        form.setCity("Lahore");
        form.setLatitude(95.0);
        form.setLongitude(74.3);

        assertThrows(BusinessRuleException.class, () -> service.updateProfile(donor, form));
    }

    @Test
    void updateHospitalLocationSavesTheNewPoint() {
        com.bloodlink.model.Hospital hospital = new com.bloodlink.model.Hospital();
        hospital.setId(7L);
        com.bloodlink.dto.HospitalLocationForm form = new com.bloodlink.dto.HospitalLocationForm();
        form.setLatitude(31.55);
        form.setLongitude(74.34);

        service.updateHospitalLocation(hospital, form);

        org.mockito.Mockito.verify(hospitals).updateLocation(7L, 31.55, 74.34);
    }

    @Test
    void updateHospitalLocationRejectsAMissingPoint() {
        com.bloodlink.model.Hospital hospital = new com.bloodlink.model.Hospital();
        hospital.setId(7L);
        com.bloodlink.dto.HospitalLocationForm form = new com.bloodlink.dto.HospitalLocationForm();

        assertThrows(BusinessRuleException.class, () -> service.updateHospitalLocation(hospital, form));
    }

    private RegistrationForm validDonor() {
        RegistrationForm form = new RegistrationForm();
        form.setFullName("Ayesha Khan");
        form.setEmail("donor@bloodlink.test");
        form.setPassword("Donor@123");
        form.setPhone("03001234567");
        form.setBloodGroup(BloodGroup.O_NEG);
        form.setBirthDate(LocalDate.now().minusYears(30));
        form.setCity("Lahore");
        form.setArea("Gulberg");
        form.setLatitude(31.5204);
        form.setLongitude(74.3587);
        return form;
    }
}
