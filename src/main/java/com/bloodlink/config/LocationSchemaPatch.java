package com.bloodlink.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Adds latitude and longitude to databases created before those columns existed.
 * schema.sql only creates a table when it is missing, so an old database needs this alter.
 */
@Component
@Order(0)
public class LocationSchemaPatch implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(LocationSchemaPatch.class);

    private final JdbcTemplate jdbc;

    public LocationSchemaPatch(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        addColumn("donors", "latitude", "DECIMAL(9,6) NULL");
        addColumn("donors", "longitude", "DECIMAL(9,6) NULL");
        addColumn("hospitals", "latitude", "DECIMAL(9,6) NULL");
        addColumn("hospitals", "longitude", "DECIMAL(9,6) NULL");
        addColumn("blood_requests", "latitude", "DECIMAL(9,6) NULL");
        addColumn("blood_requests", "longitude", "DECIMAL(9,6) NULL");
        backfillKnownPlaces();
    }

    private void addColumn(String table, String column, String definition) {
        Integer count = jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.columns
                WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?
                """, Integer.class, table, column);
        if (count != null && count > 0) {
            return;
        }
        jdbc.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        log.info("Added {}.{}", table, column);
    }

    /** Fills the demo hospital and the Lahore areas used by the seeded donors, when coordinates are still empty. */
    private void backfillKnownPlaces() {
        jdbc.update("""
                UPDATE hospitals SET latitude = 31.549700, longitude = 74.343600
                WHERE latitude IS NULL AND name = 'Lahore General Hospital'
                """);
        place("gulberg", 31.520400, 74.358700);
        place("johar town", 31.469700, 74.272800);
        place("model town", 31.483200, 74.316200);
        jdbc.update("""
                UPDATE blood_requests r
                JOIN hospitals h ON h.id = r.hospital_id
                SET r.latitude = h.latitude, r.longitude = h.longitude
                WHERE r.latitude IS NULL AND h.latitude IS NOT NULL
                """);
    }

    private void place(String area, double latitude, double longitude) {
        jdbc.update("""
                UPDATE donors SET latitude = ?, longitude = ?
                WHERE latitude IS NULL AND LOWER(city) = 'lahore' AND LOWER(area) = ?
                """, latitude, longitude, area);
    }
}
