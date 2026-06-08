package com.hitachi.exam;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class DatabaseMigrationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void flywayCreatesSmartparkTables() {
        assertEquals(1, tableCount("PARKING_LOTS"));
        assertEquals(1, tableCount("VEHICLES"));
        assertEquals(1, tableCount("PARKING_SESSIONS"));
    }

    @Test
    void vehicleLicensePlateRejectsInvalidCharacters() {
        assertThrows(DataIntegrityViolationException.class, () ->
                jdbcTemplate.update(
                        "INSERT INTO vehicles (license_plate, type, owner_name) VALUES (?, ?, ?)",
                        "ABC 123",
                        "CAR",
                        "Jane Doe"
                )
        );
    }

    @Test
    void vehicleCanHaveOnlyOneActiveParkingSession() {
        insertParkingLot("LOT-ACTIVE", "Makati", 10, 0);
        insertVehicle("ACTIVE-123", "CAR", "Jane Doe");

        insertParkingSession("LOT-ACTIVE", "ACTIVE-123", null);

        assertThrows(DataIntegrityViolationException.class, () ->
                insertParkingSession("LOT-ACTIVE", "ACTIVE-123", null)
        );
    }

    @Test
    void vehicleCanHaveMultipleCompletedParkingSessions() {
        insertParkingLot("LOT-COMPLETED", "Pasig", 10, 0);
        insertVehicle("DONE-123", "MOTORCYCLE", "John Doe");

        insertCompletedParkingSession(
                "LOT-COMPLETED",
                "DONE-123",
                "2026-06-08 08:00:00",
                "2026-06-08 09:00:00"
        );
        insertCompletedParkingSession(
                "LOT-COMPLETED",
                "DONE-123",
                "2026-06-08 10:00:00",
                "2026-06-08 11:00:00"
        );

        Integer sessionCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM parking_sessions WHERE license_plate = ?",
                Integer.class,
                "DONE-123"
        );

        assertEquals(2, sessionCount);
    }

    private int tableCount(String tableName) {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM INFORMATION_SCHEMA.TABLES
                WHERE TABLE_SCHEMA = 'PUBLIC'
                  AND TABLE_NAME = ?
                """,
                Integer.class,
                tableName
        );

        return count == null ? 0 : count;
    }

    private void insertParkingLot(String lotId, String location, int capacity, int occupiedSpaces) {
        jdbcTemplate.update(
                "INSERT INTO parking_lots (lot_id, location, capacity, occupied_spaces) VALUES (?, ?, ?, ?)",
                lotId,
                location,
                capacity,
                occupiedSpaces
        );
    }

    private void insertVehicle(String licensePlate, String type, String ownerName) {
        jdbcTemplate.update(
                "INSERT INTO vehicles (license_plate, type, owner_name) VALUES (?, ?, ?)",
                licensePlate,
                type,
                ownerName
        );
    }

    private void insertParkingSession(String lotId, String licensePlate, String checkedOutAt) {
        jdbcTemplate.update(
                """
                INSERT INTO parking_sessions (lot_id, license_plate, checked_out_at)
                VALUES (?, ?, ?)
                """,
                lotId,
                licensePlate,
                checkedOutAt
        );
    }

    private void insertCompletedParkingSession(
            String lotId,
            String licensePlate,
            String checkedInAt,
            String checkedOutAt
    ) {
        jdbcTemplate.update(
                """
                INSERT INTO parking_sessions (lot_id, license_plate, checked_in_at, checked_out_at)
                VALUES (?, ?, ?, ?)
                """,
                lotId,
                licensePlate,
                checkedInAt,
                checkedOutAt
        );
    }
}
