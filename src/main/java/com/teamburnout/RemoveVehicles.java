package com.teamburnout;

import java.sql.*;

public class RemoveVehicles {
    public static boolean removeVehicle(String vehicleID) {
        try {
            // Find the bookings that are associated with this vehicle
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT booking_id FROM bookings WHERE vehicle_id = CAST(? AS UUID);");
            statement.setString(1, vehicleID); // Vehicle ID
            ResultSet results = statement.executeQuery();

            while (results.next()) {
                // For every booking associated with this vehicle
                // Get the booking ID
                String bookingID = results.getString("booking_id");

                // Delete the associated repair booking from the database.
                PreparedStatement statement2 = conn.prepareStatement("DELETE FROM repair_bookings WHERE booking_id = CAST(? AS UUID);");
                statement2.setString(1, bookingID); // Booking ID
                statement2.execute();

                // Delete the associated pickup booking from the database.
                statement2 = conn.prepareStatement("DELETE FROM pick_up_bookings WHERE booking_id = CAST(? AS UUID);");
                statement2.setString(1, bookingID); // Booking ID
                statement2.execute();

                // Delete the booking itself.
                statement2 = conn.prepareStatement("DELETE FROM bookings WHERE booking_id = CAST(? AS UUID);");
                statement2.setString(1, bookingID); // Booking ID
                statement2.execute();
            }

            // Delete a vehicle from the database.
            statement = conn.prepareStatement("DELETE FROM vehicles WHERE vehicle_id = CAST(? AS UUID);");
            statement.setString(1, vehicleID); // Vehicle ID
            statement.execute();

            return true;
        } catch (SQLException se) {
            System.out.print("A database error has occurred while removing a vehicle: ");
            se.printStackTrace();
            return false;
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while removing a vehicle: ");
            e.printStackTrace();
            return false;
        }
    }
}
