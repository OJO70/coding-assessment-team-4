package com.teamburnout;

import net.datafaker.Faker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class RegisterNewUser {
    static Scanner scanner = new Scanner(System.in);

    public static String registerAddress() {
        String address = "";
        while (true) {
            System.out.print("Please enter your address: ");
            address = scanner.nextLine();

            if (address.length() > 200) {
                // If the address is too long
                System.out.println("Your address must be below 200 characters. Please try again.");
            } else if (address.isBlank()) {
                // If the user did not type anything
                System.out.println("You must type your address. Please try again.");
            } else {
                // If the address fits the requirements
                break;
            }
        }

        return address;
    }

    public static String registerName() {
        String name = "";
        while (true) {
            System.out.print("Please enter your name: ");
            name = scanner.nextLine();

            if (name.length() > 50) {
                // If the name is too long
                System.out.println("Your name must be below 50 characters. Please try again.");
            } else if (name.isBlank()) {
                // If the user did not type anything
                System.out.println("You must type your name. Please try again.");
            } else {
                // If the name fits the requirements
                break;
            }
        }

        return name;
    }

    public static String registerPassword() {
        String password = "";

        while (true) {
            System.out.print("Please enter your password: ");
            password = scanner.nextLine();

            if (password.length() > 50) {
                // If the password is too long
                System.out.println("Your password must be below 50 characters. Please try again.");
            } else if (password.isBlank()) {
                // If the user did not type anything
                System.out.println("You must type your password. Please try again.");
            } else {
                // If the password fits the requirements
                break;
            }
        }

        return password;
    }

    public static String registerUsername() {
        List<String> existingUsernames = new ArrayList<>();

        try {
            // Get every username from the database
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT username FROM users;");
            ResultSet results = statement.executeQuery();

            // Add them to a list
            while (results.next()) {
                existingUsernames.add(results.getString("username"));
            }
        } catch (SQLException se) {
            System.out.print("A database error has occurred while registering a new username: ");
            se.printStackTrace();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while registering a new username: ");
            e.printStackTrace();
        }

        String username = "";
        while (true) {
            System.out.print("Please enter your username: ");
            username = scanner.nextLine();

            if (username.length() > 50) {
                // If the username is too long
                System.out.println("Your username must be below 50 characters. Please try again.");
            } else if (username.isBlank()) {
                // If the user did not type anything
                System.out.println("You must type your username. Please try again.");
            } else if (existingUsernames.contains(username)) {
                // If the username has already been taken
                System.out.println("This username has already been taken. Please try something else.");
            }else {
                // If the username fits the requirements
                break;
            }
        }

        return username;
    }

    public static void register() {
        String name = registerName();
        String address = registerAddress();
        String username = registerUsername();
        String password = registerPassword();
        String new_id = "";

        try {
            // Insert a fake user into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO users (user_id, name, username, password, address) VALUES (CAST(? AS UUID), ?, ?, ?, ?);");

            new_id = new Faker(Locale.UK).credentials().userId("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
            statement.setString(1, new_id); // User ID
            statement.setString(2, name); // Full name
            statement.setString(3, username); // Username
            statement.setString(4, password); // Password
            statement.setString(5, address); // Address
            statement.execute();
        } catch (SQLException se) {
            System.out.print("A database error has occurred while registering a new user: ");
            se.printStackTrace();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while registering a new user: ");
            e.printStackTrace();
        }

        // Ensure that the user is logged in
        Login.user_id = new_id;
        Login.user_name = name;

        // Let the user know that they have successfully registered
        System.out.println("\nYou have successfully registered!");
        LoggedInMenu.main();
    }
}
