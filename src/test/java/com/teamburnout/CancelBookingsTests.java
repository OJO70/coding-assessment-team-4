package com.teamburnout;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CancelBookingsTests {
    @Test
    void testSuccessfulCancellation() throws SQLException {
        // Create a fake user and vehicle
        ViewBookingTests.addFakeUser();
        String vehicleID = ViewBookingTests.addFakeVehicle();

        // Create a booking for the fake user
        String bookingID = ViewBookingTests.addFakeBooking(
            Login.user_id,
            vehicleID
        );

        // Cancel the booking
        int rowsUpdated = CancelBooking.updateBookingCancellation(
            bookingID,
            Login.user_id
        );

        // Check that exactly one booking was updated
        assertEquals(1, rowsUpdated);

        // Check that the booking is marked as cancelled
        Connection conn = Database.getConnection();

        PreparedStatement statement = conn.prepareStatement(
            "SELECT cancelled FROM Bookings WHERE booking_id = CAST(? AS UUID);"
        );

        statement.setString(1, bookingID);

        ResultSet results = statement.executeQuery();

        assertTrue(results.next());
        assertTrue(results.getBoolean("cancelled"));

        conn.close();
    }
    
    @Test
    void testInvalidBookingID() throws SQLException {

        // Create a fake user
        ViewBookingTests.addFakeUser();

        // Generate a UUID that doesn't belong to a booking
        String bookingID = java.util.UUID.randomUUID().toString();

        // Attempting to cancel the nonexistent booking
        int rowsUpdated = CancelBooking.updateBookingCancellation(
            bookingID,
            Login.user_id
        );

        // Check that no bookings were updated
        assertEquals(0, rowsUpdated);
    }
}
