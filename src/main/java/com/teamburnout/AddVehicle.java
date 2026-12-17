package com.teamburnout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.UUID;
import java.sql.SQLException;

public class AddVehicle {

    private static String ask(String prompt){
        while(true){
            System.out.print(prompt);
            String input = MainMenu.stdin.nextLine().trim();
            if(!input.isEmpty()){
                return input;
            }

            System.out.println("This cant be empty");
        }
    }

    // keeps asking until the admin types one of the locations in the Location enum
    private static Location askLocation() {
        System.out.println("Available locations:");
        for (Location location : Location.values()) {
            System.out.println(location);
        }

        while (true) {
            try {
                return Location.valueOf(ask("Location: ").toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid location! Please select from the available locations.");
            }
        }
    }

    public static void main() {
        System.out.println("-- Add a vehicle -- ");

        // asking the admin to enter the make, model, colour and location of the vehicle they're creating
        String make = ask("Make: ");
        String model = ask("Model: ");
        String colour = ask("Colour: ");
        Location location = askLocation();

        // making sure the details are correct
        System.out.print("\nPlease check the details:\n");
        System.out.printf("Make: %s\nModel: %s\nColour: %s\nLocation: %s\n", make, model, colour, location);
        System.out.print("Add this vehicle? (y/n) ");

        if(!MainMenu.stdin.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.print("Cancelled. No vehicle was added.\n");
            return;
        }

        // inserting the vehicle into the database
        String sql = "INSERT INTO Vehicles (vehicle_id, make, model, colour, current_location) VALUES(?, ?, ?, ?, ?);";

        try(Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement(sql)) {

            UUID id = UUID.randomUUID();
            statement.setObject(1, id);
            statement.setString(2, make);
            statement.setString(3, model);
            statement.setString(4, colour);
            statement.setString(5, location.name());
            statement.executeUpdate();

            System.out.printf("Vehicle added successfully (id: %s).\n", id);

        } catch (SQLException se){
            System.out.print("Database error occurred: ");
            se.printStackTrace();
        }
    }
}