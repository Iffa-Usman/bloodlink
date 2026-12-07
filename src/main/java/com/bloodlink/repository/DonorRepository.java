package com.bloodlink.repository;

import com.bloodlink.model.AppUser;
import com.bloodlink.model.BloodGroup;
import com.bloodlink.model.Donor;
import com.bloodlink.model.Role;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class DonorRepository {

    private static final String SELECT = """
            SELECT d.id, d.user_id, d.blood_group, d.city, d.area, d.latitude, d.longitude, d.phone,
                   d.birth_date, d.available, d.last_donation_date,
                   u.email, u.full_name, u.role, u.enabled
            FROM donors d
            JOIN users u ON u.id = d.user_id
            """;

    private final JdbcTemplate jdbc;

    public DonorRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(Donor donor) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO donors
                        (user_id, blood_group, city, area, latitude, longitude, phone, birth_date, available, last_donation_date)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, donor.getUserId());
            ps.setString(2, donor.getBloodGroup().name());
            ps.setString(3, donor.getCity());
            ps.setString(4, donor.getArea());
            JdbcSupport.setDecimal(ps, 5, donor.getLatitude());
            JdbcSupport.setDecimal(ps, 6, donor.getLongitude());
            ps.setString(7, donor.getPhone());
            JdbcSupport.setDate(ps, 8, donor.getBirthDate());
            ps.setBoolean(9, donor.isAvailable());
            JdbcSupport.setDate(ps, 10, donor.getLastDonationDate());
            return ps;
        }, keys);
        return JdbcSupport.key(keys);
    }

    public Optional<Donor> findById(Long id) {
        return one(SELECT + " WHERE d.id = ?", id);
    }

    public Optional<Donor> findByUserId(Long userId) {
        return one(SELECT + " WHERE d.user_id = ?", userId);
    }

    /** Available donors. Blood group, distance, and the 90-day gap are checked in the service. */
    public List<Donor> findAvailable() {
        return jdbc.query(SELECT + " WHERE d.available = TRUE", this::mapDonor);
    }

    public void updateAvailable(long donorId, boolean available) {
        jdbc.update("UPDATE donors SET available = ? WHERE id = ?", available, donorId);
    }

    public void updateProfile(long donorId, String phone, String city, String area, double latitude, double longitude) {
        jdbc.update("UPDATE donors SET phone = ?, city = ?, area = ?, latitude = ?, longitude = ? WHERE id = ?",
                phone, city, area, latitude, longitude, donorId);
    }

    public void updateLastDonationDate(long donorId, LocalDate date) {
        jdbc.update("UPDATE donors SET last_donation_date = ? WHERE id = ?",
                date == null ? null : java.sql.Date.valueOf(date), donorId);
    }

    public long count() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM donors", Long.class);
        return count == null ? 0L : count;
    }

    public Map<BloodGroup, Long> countByBloodGroup() {
        Map<BloodGroup, Long> counts = new EnumMap<>(BloodGroup.class);
        jdbc.query("SELECT blood_group, COUNT(*) AS total FROM donors GROUP BY blood_group", rs -> {
            counts.put(BloodGroup.valueOf(rs.getString("blood_group")), rs.getLong("total"));
        });
        return counts;
    }

    private Optional<Donor> one(String sql, Object id) {
        List<Donor> rows = jdbc.query(sql, this::mapDonor, id);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(rows.get(0));
    }

    private Donor mapDonor(ResultSet rs, int rowNum) throws SQLException {
        Donor donor = new Donor();
        donor.setId(rs.getLong("id"));
        donor.setUserId(rs.getLong("user_id"));
        donor.setBloodGroup(BloodGroup.valueOf(rs.getString("blood_group")));
        donor.setCity(rs.getString("city"));
        donor.setArea(rs.getString("area"));
        donor.setLatitude(JdbcSupport.decimal(rs, "latitude"));
        donor.setLongitude(JdbcSupport.decimal(rs, "longitude"));
        donor.setPhone(rs.getString("phone"));
        donor.setBirthDate(JdbcSupport.date(rs, "birth_date"));
        donor.setAvailable(rs.getBoolean("available"));
        donor.setLastDonationDate(JdbcSupport.date(rs, "last_donation_date"));

        AppUser user = new AppUser();
        user.setId(donor.getUserId());
        user.setEmail(rs.getString("email"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setEnabled(rs.getBoolean("enabled"));
        donor.setUser(user);
        return donor;
    }
}
