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
    public static void main() {
        System.out.println("-- Add a vehicle -- ");

        // checking if the user is an admin
        System.out.print("Enter your username: ");
        String adminUser = MainMenu.stdin.nextLine();
        System.out.print("Enter your password: ");
        String adminPass = MainMenu.stdin.nextLine();

        if(!Login.loginAsAdmin(adminUser, adminPass)){
            System.out.println("Access denied. Only admins can add vehicles");
            return;

        }
        // asking the admin to enter the make, model and colour of the vehicle they're creating
        String make = ask("Make: ");
        String model = ask("Model: ");
        String colour = ask("Colour: ");

        // making sure the details are correct
        System.out.print("\n Please check the details:\n");
        System.out.printf("Make: %s\n Model: %s\n Colour: %s\n", make, model,colour);
        System.out.print("Add this vehicle? (y/n)");

        if(!MainMenu.stdin.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.print("Cancelled. No vehicle was added.\n");
            return;
        }
        // inserting the vehicle into the database
        String sql = "INSERT INTO Vehicles (vehicle_id, make, model, colour) VALUES(?, ?, ?, ?);";

        try(Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement(sql)) {

            UUID id = UUID.randomUUID();
            statement.setObject(1, id);
            statement.setObject(2, make);
            statement.setObject(3, model);
            statement.setObject(4, colour);
            statement.executeUpdate();

            System.out.printf("Vehicle added successfully (id: %s).\n", id);

        } catch (SQLException se){
            System.out.print("Database error occurred: ");
            se.printStackTrace();
        }


    }

}
