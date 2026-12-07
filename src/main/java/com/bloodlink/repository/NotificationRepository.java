package com.bloodlink.repository;

import com.bloodlink.model.Notification;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Repository
public class NotificationRepository {

    private final JdbcTemplate jdbc;

    public NotificationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(Notification notification) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO notifications (donor_id, request_id, message, created_at, seen) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, notification.getDonorId());
            if (notification.getRequestId() == null) {
                ps.setNull(2, java.sql.Types.BIGINT);
            } else {
                ps.setLong(2, notification.getRequestId());
            }
            ps.setString(3, notification.getMessage());
            JdbcSupport.setDateTime(ps, 4, notification.getCreatedAt());
            ps.setBoolean(5, notification.isSeen());
            return ps;
        }, keys);
        return JdbcSupport.key(keys);
    }

    public List<Notification> findLatestForDonor(long donorId, int limit) {
        return jdbc.query("""
                SELECT id, donor_id, request_id, message, created_at, seen
                FROM notifications
                WHERE donor_id = ?
                ORDER BY created_at DESC
                LIMIT ?
                """, this::mapNotification, donorId, limit);
    }

    public long countUnseen(long donorId) {
        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM notifications WHERE donor_id = ? AND seen = FALSE", Long.class, donorId);
        return count == null ? 0L : count;
    }

    public void markAllSeen(long donorId) {
        jdbc.update("UPDATE notifications SET seen = TRUE WHERE donor_id = ?", donorId);
    }

    private Notification mapNotification(ResultSet rs, int rowNum) throws SQLException {
        Notification notification = new Notification();
        notification.setId(rs.getLong("id"));
        notification.setDonorId(rs.getLong("donor_id"));
        long requestId = rs.getLong("request_id");
        if (!rs.wasNull()) {
            notification.setRequestId(requestId);
        }
        notification.setMessage(rs.getString("message"));
        notification.setCreatedAt(JdbcSupport.dateTime(rs, "created_at"));
        notification.setSeen(rs.getBoolean("seen"));
        return notification;
    }
}
