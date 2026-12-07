package com.bloodlink.repository;

import com.bloodlink.model.AppUser;
import com.bloodlink.model.BloodGroup;
import com.bloodlink.model.BloodRequest;
import com.bloodlink.model.Donation;
import com.bloodlink.model.DonationStatus;
import com.bloodlink.model.Donor;
import com.bloodlink.model.Hospital;
import com.bloodlink.model.RequestStatus;
import com.bloodlink.model.Role;
import com.bloodlink.model.Urgency;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class DonationRepository {

    private static final String SELECT = """
            SELECT dn.id AS donation_id, dn.donor_id, dn.request_id, dn.status AS donation_status,
                   dn.pledged_at, dn.completed_on,
                   d.id AS donor_id_col, d.user_id AS donor_user_id, d.blood_group AS donor_blood_group,
                   d.city AS donor_city, d.area AS donor_area, d.phone AS donor_phone,
                   d.birth_date AS donor_birth_date, d.available AS donor_available,
                   d.last_donation_date AS donor_last_donation_date,
                   du.email AS donor_email, du.full_name AS donor_full_name,
                   r.id AS request_id_col, r.hospital_id AS request_hospital_id,
                   r.blood_group AS request_blood_group,
                   r.units_needed, r.units_fulfilled, r.urgency, r.city AS request_city,
                   r.area AS request_area, r.note, r.status AS request_status, r.created_at,
                   h.id AS hospital_id, h.user_id AS hospital_user_id, h.name AS hospital_name,
                   h.city AS hospital_city, h.address AS hospital_address, h.phone AS hospital_phone,
                   h.verified AS hospital_verified, hu.email AS hospital_email
            FROM donations dn
            JOIN donors d ON d.id = dn.donor_id
            JOIN users du ON du.id = d.user_id
            JOIN blood_requests r ON r.id = dn.request_id
            JOIN hospitals h ON h.id = r.hospital_id
            JOIN users hu ON hu.id = h.user_id
            """;

    private final JdbcTemplate jdbc;

    public DonationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(Donation donation) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO donations (donor_id, request_id, status, pledged_at, completed_on) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, donation.getDonorId());
            ps.setLong(2, donation.getRequestId());
            ps.setString(3, donation.getStatus().name());
            JdbcSupport.setDateTime(ps, 4, donation.getPledgedAt());
            JdbcSupport.setDate(ps, 5, donation.getCompletedOn());
            return ps;
        }, keys);
        return JdbcSupport.key(keys);
    }

    public Optional<Donation> findById(Long id) {
        return one(SELECT + " WHERE dn.id = ?", id);
    }

    public Optional<Donation> findByDonorAndRequest(Long donorId, Long requestId) {
        return one(SELECT + " WHERE dn.donor_id = ? AND dn.request_id = ?", donorId, requestId);
    }

    public List<Donation> findByDonorId(Long donorId) {
        return jdbc.query(SELECT + " WHERE dn.donor_id = ? ORDER BY dn.pledged_at DESC", this::mapDonation, donorId);
    }

    public List<Donation> findByRequestId(Long requestId) {
        return jdbc.query(SELECT + " WHERE dn.request_id = ? ORDER BY dn.pledged_at", this::mapDonation, requestId);
    }

    public boolean markCompleted(long donationId, LocalDate completedOn) {
        int updated = jdbc.update("""
                UPDATE donations
                SET status = ?, completed_on = ?
                WHERE id = ? AND status = ?
                """,
                DonationStatus.COMPLETED.name(),
                java.sql.Date.valueOf(completedOn),
                donationId,
                DonationStatus.PLEDGED.name());
    
        return updated == 1;
    }

    /** Brings a cancelled pledge back to PLEDGED with a fresh pledge time. */
    public void reactivate(long donationId, java.time.LocalDateTime pledgedAt) {
        jdbc.update("UPDATE donations SET status = ?, pledged_at = ?, completed_on = NULL WHERE id = ?",
                DonationStatus.PLEDGED.name(), java.sql.Timestamp.valueOf(pledgedAt), donationId);
    }

    /** Cancels pledges that belong to approved requests that have just expired. Run before the requests are marked EXPIRED. */
    public int cancelPledgesOnExpiredRequests(java.time.LocalDateTime now) {
        return jdbc.update("""
                UPDATE donations SET status = ?
                WHERE status = ?
                  AND request_id IN (SELECT id FROM blood_requests
                                     WHERE status = ? AND expires_at IS NOT NULL AND expires_at < ?)
                """, DonationStatus.CANCELLED.name(), DonationStatus.PLEDGED.name(),
                RequestStatus.APPROVED.name(), java.sql.Timestamp.valueOf(now));
    }

    public void updateStatus(long donationId, DonationStatus status) {
        jdbc.update("UPDATE donations SET status = ? WHERE id = ?", status.name(), donationId);
    }

    public long countByStatus(DonationStatus status) {
        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM donations WHERE status = ?", Long.class, status.name());
        return count == null ? 0L : count;
    }

    private Optional<Donation> one(String sql, Object... args) {
        List<Donation> rows = jdbc.query(sql, this::mapDonation, args);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(rows.get(0));
    }

    private Donation mapDonation(ResultSet rs, int rowNum) throws SQLException {
        Donation donation = new Donation();
        donation.setId(rs.getLong("donation_id"));
        donation.setDonorId(rs.getLong("donor_id"));
        donation.setRequestId(rs.getLong("request_id"));
        donation.setStatus(DonationStatus.valueOf(rs.getString("donation_status")));
        donation.setPledgedAt(JdbcSupport.dateTime(rs, "pledged_at"));
        donation.setCompletedOn(JdbcSupport.date(rs, "completed_on"));

        Donor donor = new Donor();
        donor.setId(rs.getLong("donor_id_col"));
        donor.setUserId(rs.getLong("donor_user_id"));
        donor.setBloodGroup(BloodGroup.valueOf(rs.getString("donor_blood_group")));
        donor.setCity(rs.getString("donor_city"));
        donor.setArea(rs.getString("donor_area"));
        donor.setPhone(rs.getString("donor_phone"));
        donor.setBirthDate(JdbcSupport.date(rs, "donor_birth_date"));
        donor.setAvailable(rs.getBoolean("donor_available"));
        donor.setLastDonationDate(JdbcSupport.date(rs, "donor_last_donation_date"));
        AppUser donorUser = new AppUser();
        donorUser.setId(donor.getUserId());
        donorUser.setEmail(rs.getString("donor_email"));
        donorUser.setFullName(rs.getString("donor_full_name"));
        donorUser.setRole(Role.DONOR);
        donor.setUser(donorUser);
        donation.setDonor(donor);

        BloodRequest request = new BloodRequest();
        request.setId(rs.getLong("request_id_col"));
        request.setHospitalId(rs.getLong("request_hospital_id"));
        request.setBloodGroup(BloodGroup.valueOf(rs.getString("request_blood_group")));
        request.setUnitsNeeded(rs.getInt("units_needed"));
        request.setUnitsFulfilled(rs.getInt("units_fulfilled"));
        request.setUrgency(Urgency.valueOf(rs.getString("urgency")));
        request.setCity(rs.getString("request_city"));
        request.setArea(rs.getString("request_area"));
        request.setNote(rs.getString("note"));
        request.setStatus(RequestStatus.valueOf(rs.getString("request_status")));
        request.setCreatedAt(JdbcSupport.dateTime(rs, "created_at"));

        Hospital hospital = new Hospital();
        hospital.setId(rs.getLong("hospital_id"));
        hospital.setUserId(rs.getLong("hospital_user_id"));
        hospital.setName(rs.getString("hospital_name"));
        hospital.setCity(rs.getString("hospital_city"));
        hospital.setAddress(rs.getString("hospital_address"));
        hospital.setPhone(rs.getString("hospital_phone"));
        hospital.setVerified(rs.getBoolean("hospital_verified"));
        AppUser hospitalUser = new AppUser();
        hospitalUser.setId(hospital.getUserId());
        hospitalUser.setEmail(rs.getString("hospital_email"));
        hospitalUser.setRole(Role.HOSPITAL);
        hospital.setUser(hospitalUser);
        request.setHospital(hospital);
        donation.setRequest(request);
        return donation;
    }
}
