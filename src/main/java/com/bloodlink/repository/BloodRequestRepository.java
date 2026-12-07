package com.bloodlink.repository;

import com.bloodlink.model.AppUser;
import com.bloodlink.model.BloodGroup;
import com.bloodlink.model.BloodRequest;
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
import java.util.List;
import java.util.Optional;

@Repository
public class BloodRequestRepository {

    private static final String SELECT = """
            SELECT r.id, r.hospital_id, r.blood_group, r.units_needed, r.units_fulfilled,
                   r.urgency, r.city, r.area, r.latitude, r.longitude, r.note, r.status, r.created_at, r.expires_at,
                   h.id AS h_id, h.user_id AS h_user_id, h.name AS h_name, h.city AS h_city,
                   h.address AS h_address, h.phone AS h_phone, h.verified AS h_verified,
                   u.email AS u_email, u.full_name AS u_full_name, u.role AS u_role, u.enabled AS u_enabled
            FROM blood_requests r
            JOIN hospitals h ON h.id = r.hospital_id
            JOIN users u ON u.id = h.user_id
            """;

    private final JdbcTemplate jdbc;

    public BloodRequestRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(BloodRequest request) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO blood_requests
                        (hospital_id, blood_group, units_needed, units_fulfilled, urgency, city, area, note, status, created_at,
                         latitude, longitude)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, request.getHospitalId());
            ps.setString(2, request.getBloodGroup().name());
            ps.setInt(3, request.getUnitsNeeded());
            ps.setInt(4, request.getUnitsFulfilled());
            ps.setString(5, request.getUrgency().name());
            ps.setString(6, request.getCity());
            ps.setString(7, request.getArea());
            ps.setString(8, request.getNote());
            ps.setString(9, request.getStatus().name());
            JdbcSupport.setDateTime(ps, 10, request.getCreatedAt());
            JdbcSupport.setDecimal(ps, 11, request.getLatitude());
            JdbcSupport.setDecimal(ps, 12, request.getLongitude());
            return ps;
        }, keys);
        return JdbcSupport.key(keys);
    }

    public Optional<BloodRequest> findById(Long id) {
        return one(SELECT + " WHERE r.id = ?", id);
    }

    public List<BloodRequest> findByHospitalId(Long hospitalId) {
        return jdbc.query(SELECT + " WHERE r.hospital_id = ? ORDER BY r.created_at DESC", this::mapRequest, hospitalId);
    }

    public List<BloodRequest> findPendingOldestFirst() {
        return jdbc.query(SELECT + " WHERE r.status = ? ORDER BY r.created_at ASC",
                this::mapRequest, RequestStatus.PENDING.name());
    }

    /** Every approved request. Distance and city rules are applied in the service. */
    public List<BloodRequest> findApproved() {
        return jdbc.query(SELECT + " WHERE r.status = ? ORDER BY r.created_at DESC",
                this::mapRequest, RequestStatus.APPROVED.name());
    }

    public List<BloodRequest> findApprovedInCity(String city) {
        return jdbc.query(SELECT + " WHERE r.status = ? AND LOWER(r.city) = LOWER(?) ORDER BY r.created_at DESC",
                this::mapRequest, RequestStatus.APPROVED.name(), city);
    }

    public void updateStatus(long requestId, RequestStatus status) {
        jdbc.update("UPDATE blood_requests SET status = ? WHERE id = ?", status.name(), requestId);
    }

    public void updateExpiresAt(long requestId, java.time.LocalDateTime expiresAt) {
        jdbc.update("UPDATE blood_requests SET expires_at = ? WHERE id = ?",
                java.sql.Timestamp.valueOf(expiresAt), requestId);
    }

    /** Marks every approved request whose expiry time has passed as EXPIRED. Returns how many changed. */
    public int expireApprovedBefore(java.time.LocalDateTime now) {
        return jdbc.update(
                "UPDATE blood_requests SET status = ? WHERE status = ? AND expires_at IS NOT NULL AND expires_at < ?",
                RequestStatus.EXPIRED.name(), RequestStatus.APPROVED.name(), java.sql.Timestamp.valueOf(now));
    }

    public boolean incrementUnitsFulfilled(long requestId) {
        int updated = jdbc.update("""
                UPDATE blood_requests
                SET units_fulfilled = units_fulfilled + 1,
                    status = CASE
                        WHEN units_fulfilled + 1 >= units_needed THEN ?
                        ELSE status
                    END
                WHERE id = ?
                  AND status = ?
                  AND units_fulfilled < units_needed
                """,
                RequestStatus.FULFILLED.name(),
                requestId,
                RequestStatus.APPROVED.name());
    
        return updated == 1;
    }

    public long countByStatus(RequestStatus status) {
        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM blood_requests WHERE status = ?", Long.class, status.name());
        return count == null ? 0L : count;
    }

    private Optional<BloodRequest> one(String sql, Object id) {
        List<BloodRequest> rows = jdbc.query(sql, this::mapRequest, id);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(rows.get(0));
    }

    private BloodRequest mapRequest(ResultSet rs, int rowNum) throws SQLException {
        BloodRequest request = new BloodRequest();
        request.setId(rs.getLong("id"));
        request.setHospitalId(rs.getLong("hospital_id"));
        request.setBloodGroup(BloodGroup.valueOf(rs.getString("blood_group")));
        request.setUnitsNeeded(rs.getInt("units_needed"));
        request.setUnitsFulfilled(rs.getInt("units_fulfilled"));
        request.setUrgency(Urgency.valueOf(rs.getString("urgency")));
        request.setCity(rs.getString("city"));
        request.setArea(rs.getString("area"));
        request.setLatitude(JdbcSupport.decimal(rs, "latitude"));
        request.setLongitude(JdbcSupport.decimal(rs, "longitude"));
        request.setNote(rs.getString("note"));
        request.setStatus(RequestStatus.valueOf(rs.getString("status")));
        request.setCreatedAt(JdbcSupport.dateTime(rs, "created_at"));
        request.setExpiresAt(JdbcSupport.dateTime(rs, "expires_at"));

        Hospital hospital = new Hospital();
        hospital.setId(rs.getLong("h_id"));
        hospital.setUserId(rs.getLong("h_user_id"));
        hospital.setName(rs.getString("h_name"));
        hospital.setCity(rs.getString("h_city"));
        hospital.setAddress(rs.getString("h_address"));
        hospital.setPhone(rs.getString("h_phone"));
        hospital.setVerified(rs.getBoolean("h_verified"));

        AppUser user = new AppUser();
        user.setId(hospital.getUserId());
        user.setEmail(rs.getString("u_email"));
        user.setFullName(rs.getString("u_full_name"));
        user.setRole(Role.valueOf(rs.getString("u_role")));
        user.setEnabled(rs.getBoolean("u_enabled"));
        hospital.setUser(user);
        request.setHospital(hospital);
        return request;
    }
}
