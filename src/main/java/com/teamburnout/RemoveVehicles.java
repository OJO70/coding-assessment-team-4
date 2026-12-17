package com.teamburnout;

import java.sql.*;
import java.util.ArrayList;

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

    public static void chooseVehicleToRemove() {
        ArrayList<String[]> vehicles = new ArrayList<>();
        try {
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT vehicle_id, make, model, colour FROM vehicles;");
            ResultSet results = statement.executeQuery();

            while (results.next()) {
                String[] vehicle = {
                        results.getString("vehicle_id"),
                        results.getString("make"),
                        results.getString("model"),
                        results.getString("colour")
                };

                // Print each vehicle
                System.out.printf("\n\nVehicle %d:\nMake: %s\nModel: %s\nColour: %s", vehicles.size() + 1, vehicle[1], vehicle[2], vehicle[3]);

                // Store each vehicle
                vehicles.add(vehicle);
            }
        } catch (SQLException se) {
            System.out.print("A database error has occurred: ");
            se.printStackTrace();
        }

        // Prompt the user to remove a vehicle
        System.out.print("\nChoose the vehicle you want to remove.\n");
        int vehicleNo = MainMenuParser.consoleInt(vehicles.size());

        // Remove the requested vehicle
        System.out.printf("\n\nRemoving vehicle:\nMake: %s\nModel: %s\nColour: %s\n", vehicles.get(vehicleNo - 1)[1], vehicles.get(vehicleNo - 1)[2], vehicles.get(vehicleNo - 1)[3]);
        removeVehicle(vehicles.get(vehicleNo - 1)[0]);
    }
}
