package com.teamburnout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class Vehicles {

    // Shows available cars as a numbered list and returns the ID of the one picked by the user
    public static UUID chooseAvailableVehicle(Location pickUpLocation, LocalDateTime pickUp, LocalDateTime dropOff) {
        List<UUID> vehicleIds = new ArrayList<>();

        // Hide a car if it has an old booking that overlaps the new request
        String sql = "SELECT vehicle_id, make, model, colour, current_location FROM Vehicles "
                + "  WHERE UPPER(current_location) = UPPER(?) "
                + "  AND vehicle_id NOT IN ("
                + "  SELECT vehicle_id FROM Bookings "
                + "  WHERE cancelled = FALSE "
                + "  AND suspended = FALSE "
                + "  AND start_time < ? " // old start is before the new end
                + "  AND end_time > ?" // old end is after the new start
                + ") ORDER BY make";

        try (Connection connection = Database.getConnection()) {
            PreparedStatement findAvailable = connection.prepareStatement(sql);
            findAvailable.setString(1, pickUpLocation.name());
            findAvailable.setTimestamp(2, Timestamp.valueOf(dropOff));
            findAvailable.setTimestamp(3, Timestamp.valueOf(pickUp));
            ResultSet cars = findAvailable.executeQuery();

            // read each available car from the results
            System.out.println("\n\nAvailable cars:\n");
            while (cars.next()) {
                UUID id = UUID.fromString(cars.getString("vehicle_id"));
                String make = cars.getString("make");
                String model = cars.getString("model");
                String colour = cars.getString("colour");
                String location = cars.getString("current_location");

                // Skip this car if it won't be at the customer location
                boolean sameLocation = location.equalsIgnoreCase(pickUpLocation.name());
                if (sameLocation == false) {
                    continue;
                }

                // available vehicles printed
                vehicleIds.add(id);
                System.out.println("[" + vehicleIds.size() + "] " + "Make: " + make);
                System.out.println("    Model: " + model);
                System.out.println("    Colour: " + colour);
                System.out.println("    Location: " + location);
                System.out.println();
            }
        } catch (Exception exception) {
            System.out.println("Something went wrong loading the cars: " + exception.getMessage());
            return null;
        }

        if (vehicleIds.isEmpty()) {
            System.out.println("No cars are available at " + pickUpLocation + " for those dates.");
            return null;
        }

        int userChoice = MainMenuParser.consoleInt(vehicleIds.size());
        return vehicleIds.get(userChoice - 1);
    }

    public static boolean isVehicleAvailable(
            String vehicleID,
            String bookingID,
            LocalDateTime newPickupDate,
            LocalDateTime newDropoffDate
    ) throws SQLException {

        String sql = "SELECT COUNT(*) FROM Bookings "
                + "WHERE vehicle_id = CAST(? AS UUID) "
                + "AND booking_id != CAST(? AS UUID) "
                + "AND cancelled = FALSE "
                + "AND suspended = FALSE "
                + "AND start_time < ? "
                + "AND end_time > ?;";

        try (Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, vehicleID);
            statement.setString(2, bookingID);
            statement.setTimestamp(3, Timestamp.valueOf(newDropoffDate));
            statement.setTimestamp(4, Timestamp.valueOf(newPickupDate));

            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return results.getInt(1) == 0;
                }
            }
        }

        return false;
    }
}