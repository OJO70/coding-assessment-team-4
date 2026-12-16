package com.teamburnout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Vehicles {

    // Shows available cars as a numbered list and returns the ID of the one picked
    // by the user
    public static UUID chooseAvailableVehicle() {
        List<UUID> vehicleIds = new ArrayList<>();

        String sql = "SELECT vehicle_id, make, model, colour, current_location FROM Vehicles "
                + "WHERE vehicle_id NOT IN (SELECT vehicle_id FROM Bookings) ORDER BY make";

        try (Connection connection = Database.getConnection()) {
            PreparedStatement findAvailable = connection.prepareStatement(sql);
            ResultSet cars = findAvailable.executeQuery();

            // read each available car from the results
            System.out.println("\n\nAvailable cars:\n");
            while (cars.next()) {
                UUID id = UUID.fromString(cars.getString("vehicle_id"));
                String make = cars.getString("make");
                String model = cars.getString("model");
                String colour = cars.getString("colour");
                String location = cars.getString("current_location");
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
            System.out.println("No cars are available.");
            return null;
        }

        int userChoice = MainMenuParser.consoleInt(vehicleIds.size());
        return vehicleIds.get(userChoice - 1);
    }
}
