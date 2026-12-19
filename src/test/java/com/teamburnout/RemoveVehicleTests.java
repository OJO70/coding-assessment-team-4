package com.teamburnout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import net.datafaker.Faker;

import static org.junit.jupiter.api.Assertions.*;

public class RemoveVehicleTests {
    static Faker faker = new Faker(Locale.UK);

    @Test
    void removeValidVehicle() {
        // Add fake bookings for a vehicle
        String vehicle = ViewBookingTests.addFakeVehicle();
        ViewBookingTests.addFakeUser();

        for (int i = 0; i < faker.number().numberBetween(1, 20); i++) {
            ViewBookingTests.addFakeBooking(Login.user_id, vehicle);
        }

        // Remove the vehicle
        assertTrue(RemoveVehicles.removeVehicle(vehicle));

        try {
            // Find the bookings that are associated with this vehicle
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT booking_id FROM bookings WHERE vehicle_id = CAST(? AS UUID);");
            statement.setString(1, vehicle); // Vehicle ID
            ResultSet results = statement.executeQuery();

            // Check that the bookings don't exist
            int resultCount = 0;

            while (results.next()) {
                resultCount++;
            }

            assertEquals(0, resultCount);

            // Find the vehicle
            statement = conn.prepareStatement("SELECT vehicle_id FROM vehicles WHERE vehicle_id = CAST(? AS UUID);");
            statement.setString(1, vehicle); // Vehicle ID
            results = statement.executeQuery();

            // Check that the vehicle doesn't exist
            resultCount = 0;

            while (results.next()) {
                resultCount++;
            }

            assertEquals(0, resultCount);

            conn.close();
        } catch (SQLException se) {
            System.out.print("A database error has occurred while removing a vehicle during unit testing: ");
            se.printStackTrace();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while removing a vehicle during unit testing: ");
            e.printStackTrace();
        }
    }

    @Test
    void removeInvalidVehicle() {
        assertTrue(RemoveVehicles.removeVehicle(faker.credentials().userId("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")));
    }
}
