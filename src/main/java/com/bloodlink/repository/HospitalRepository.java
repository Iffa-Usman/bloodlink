package com.bloodlink.repository;

import com.bloodlink.model.AppUser;
import com.bloodlink.model.Hospital;
import com.bloodlink.model.Role;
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
public class HospitalRepository {

    private static final String SELECT = """
            SELECT h.id, h.user_id, h.name, h.city, h.address, h.latitude, h.longitude, h.phone, h.verified,
                   u.email, u.full_name, u.role, u.enabled
            FROM hospitals h
            JOIN users u ON u.id = h.user_id
            """;

    private final JdbcTemplate jdbc;

    public HospitalRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(Hospital hospital) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO hospitals (user_id, name, city, address, phone, verified, latitude, longitude) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, hospital.getUserId());
            ps.setString(2, hospital.getName());
            ps.setString(3, hospital.getCity());
            ps.setString(4, hospital.getAddress());
            ps.setString(5, hospital.getPhone());
            ps.setBoolean(6, hospital.isVerified());
            JdbcSupport.setDecimal(ps, 7, hospital.getLatitude());
            JdbcSupport.setDecimal(ps, 8, hospital.getLongitude());
            return ps;
        }, keys);
        return JdbcSupport.key(keys);
    }

    public Optional<Hospital> findById(Long id) {
        return one(SELECT + " WHERE h.id = ?", id);
    }

    public Optional<Hospital> findByUserId(Long userId) {
        return one(SELECT + " WHERE h.user_id = ?", userId);
    }

    public List<Hospital> findUnverified() {
        return jdbc.query(SELECT + " WHERE h.verified = FALSE ORDER BY h.id", this::mapHospital);
    }

    /** Saves the hospital's location and moves its open (pending or approved) requests to the same point. */
    public void updateLocation(long hospitalId, double latitude, double longitude) {
        jdbc.update("UPDATE hospitals SET latitude = ?, longitude = ? WHERE id = ?", latitude, longitude, hospitalId);
        jdbc.update("UPDATE blood_requests SET latitude = ?, longitude = ? WHERE hospital_id = ? AND status IN (?, ?)",
                latitude, longitude, hospitalId, "PENDING", "APPROVED");
    }

    public void setVerified(long hospitalId, boolean verified) {
        jdbc.update("UPDATE hospitals SET verified = ? WHERE id = ?", verified, hospitalId);
    }

    private Optional<Hospital> one(String sql, Object id) {
        List<Hospital> rows = jdbc.query(sql, this::mapHospital, id);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(rows.get(0));
    }

    private Hospital mapHospital(ResultSet rs, int rowNum) throws SQLException {
        Hospital hospital = new Hospital();
        hospital.setId(rs.getLong("id"));
        hospital.setUserId(rs.getLong("user_id"));
        hospital.setName(rs.getString("name"));
        hospital.setCity(rs.getString("city"));
        hospital.setAddress(rs.getString("address"));
        hospital.setLatitude(JdbcSupport.decimal(rs, "latitude"));
        hospital.setLongitude(JdbcSupport.decimal(rs, "longitude"));
        hospital.setPhone(rs.getString("phone"));
        hospital.setVerified(rs.getBoolean("verified"));

        AppUser user = new AppUser();
        user.setId(hospital.getUserId());
        user.setEmail(rs.getString("email"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setEnabled(rs.getBoolean("enabled"));
        hospital.setUser(user);
        return hospital;
    }
}
