package com.teamburnout;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;
import java.sql.PreparedStatement;

public class MakeBooking {
    public static Scanner stdin = new Scanner(System.in);

    // Variables that will be available for the entire class
    // to eventually use in the confirmation and store methods.
    private static LocalDateTime pickupDate;
    private static LocalDateTime dropoffDate;

    private static Location pickupLocation;
    private static Location dropoffLocation;

    private static String selectedVehicleId;

    public static void main() {
        // Controls the booking journey
        selectedVehicleId = null; // this just resets if they've booked before in this session

        while (true) {

            // Call the user to input their detials
            enterTimeAndDate();
            enterLocation();
            selectAvailableVehicle();
            if (selectedVehicleId == null){
                return;
            }

            boolean confirmed = confirmBooking();

            if (confirmed) {
                System.out.println("Proceeding to vehicle selection...");
                // If the user has confirmed their booking:
                // Break the loop and save the booking to the db.
                break;
                // saveBooking();

            } else {
                System.out.println("[1] Make another booking");
                System.out.println("[2] Return to user menu");

                int choice = MainMenuParser.main(2);
                // If the user types 1:
                // The entire main loop repeats for the user to input their booking detials

                if (choice == 2) {
                    break;
                }
            }
        }
    }

    public static void enterTimeAndDate() {

        // Enforces date and time formatting
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        while (true) {
            try {

                System.out.println("Please enter your desired pick-up date (DD/MM/YYYY HH:MM):\n\n");
                String pickupInput = stdin.nextLine();

                // Uses the formatter above to parse the user input.
                pickupDate = LocalDateTime.parse(pickupInput, format);

                System.out.println("Please enter your desired drop-off date (DD/MM/YYYY HH:MM):\n\n");
                String dropoffInput = stdin.nextLine();

                dropoffDate = LocalDateTime.parse(dropoffInput, format);

                // Time and date check: This checks that the date and time ar concurrent and acceptable.
                if (!dropoffDate.isAfter(pickupDate)) {
                    System.out.println("Drop-off must be after pick-up. Please try again.\n\n");
                    continue;
                    // continue; skips the rest of the code block
                }

                System.out.println("Acceptable dates provided\n\n");
                break;
                //Breaks the while loop to accept the dates.

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format! Please use DD/MM/YYYY HH:MM.\n\n");
            }
        }
    }

    public static void enterLocation() {
        // Collects the pickup location.

        System.out.println("Available locations:\n\n");

        // Lists the availables locations form the enum class.
        for (Location location : Location.values()) {
            System.out.println(location);
        }

        while (true) {

            try {
                System.out.println("Please enter your pick-up location:\n\n");
                pickupLocation = Location.valueOf(stdin.nextLine().trim().toUpperCase());

                System.out.println("Please enter your drop-off location:\n\n");
                dropoffLocation = Location.valueOf(stdin.nextLine().trim().toUpperCase());

                System.out.println("Locations accepted!");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid location! Please select from the available locations.\n");
            }
        }
    }

    public static void selectAvailableVehicle() {
        // Allows the user to select a vehicle.
        ArrayList<String[]> vehicle = new ArrayList<>();

        String sql = "SELECT v.make, v.model, v.colour, v.vehicle_id FROM Vehicles v"
                + "WHERE LOWER(v.current_location) = LOWER(?)"
                + "AND NOT EXISTS ("
                + "SELECT 1 FROM Bookings b"
                + "WHERE b.vehicle_id = v.vehicle_id"
                + "AND b.cancelled = false"
                + "AND b.start_time < ? AND b.end_time > ?"
                + ");";

        try (Connection conn = Database.getConnection()
            PreparedStatement statement = conn.prepareStatement(sql)){

        }



    }

    public static boolean confirmBooking() {
        // Displays booking details for confirmation.

        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        System.out.println("\nPlease confirm the booking details below are correct:\n");

        System.out.println("Pick-up date: " + pickupDate.format(format));
        System.out.println("Drop-off date: " + dropoffDate.format(format));

        System.out.println("Pick-up location: " + pickupLocation);
        System.out.println("Drop-off location: " + dropoffLocation);

        // Enter isVehicleAvailable confirmation method here

        // This method asks the user for the confirmation of the details they have entered
        while (true) {

            System.out.println("\nAre these details correct? (Y/N)");
            String confirmation = stdin.nextLine().trim().toUpperCase();

            if (confirmation.equals("Y")) {
                System.out.println("Booking details confirmed!");
                return true;

            } else if (confirmation.equals("N")) {
                System.out.println("Booking details not confirmed.");
                return false;

            } else {
                System.out.println("Invalid input. Please enter Y or N.");
            }
        }

    }

    public static void saveBooking() {
        // Saves the booking to PostgreSQL.
        // All the SQL will be defined here.
    }
}
