package com.teamburnout;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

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


        while (true) {

            selectedVehicleId = null; // this just resets if they've booked before in this session

            // Call the user to input their detials
            enterTimeAndDate();
            enterLocation();
            selectAvailableVehicle();
            if (selectedVehicleId == null) {
                return;
            }

            boolean confirmed = confirmBooking();

            if (confirmed) {
                System.out.println("Saving your booking..");
                // If the user has confirmed their booking:
                // Break the loop and save the booking to the db.
                saveBooking();
                break;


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
        UUID vehicleId = Vehicles.chooseAvailableVehicle(
                pickupLocation,
                pickupDate,
                dropoffDate
        );

        if (vehicleId == null) {
            selectedVehicleId = null;
            return;
        }

        selectedVehicleId = vehicleId.toString();

    }

    public static void displaySelectedVehicle() {
        // Use the UUID from selectAvailableVehicle to display in the confirmBooking.

        String sql = "SELECT make, model, colour FROM Vehicles WHERE vehicle_id = CAST(? AS UUID);";

        try (Connection conn = Database.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, selectedVehicleId);

            try (ResultSet results = statement.executeQuery()) {

                if (results.next()) {
                    System.out.println("\nSelected vehicle:");
                    System.out.println("Make: " + results.getString("make"));
                    System.out.println("Model: " + results.getString("model"));
                    System.out.println("Colour: " + results.getString("colour"));
                } else {
                    System.out.println("Selected vehicle could not be found.");
                }
            }

        } catch (SQLException se) {
            System.out.println("A database error occurred.");
            se.printStackTrace();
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

        displaySelectedVehicle();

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
        String bookingSql = "INSERT INTO Bookings (booking_id, user_id, vehicle_id, booking_type, start_time, end_time, total_booking_cost, suspended, cancelled) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), CAST(? AS UUID), ?, ?, ?, ?, false, false);";

        String pickUpSql = "INSERT INTO pick_up_bookings (booking_id, pick_up_location, drop_off_location) "
                + "VALUES (CAST(? AS UUID), ?, ?);";

        // Placeholder pricing: £50 per day, rounded up (the cost has to be above 0)
        long hours = java.time.Duration.between(pickupDate, dropoffDate).toHours();
        long days = Math.max(1, (long) Math.ceil(hours / 24.0));
        double cost = days * 50.0;

        String bookingId = java.util.UUID.randomUUID().toString();

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false); // both inserts succeed together or not at all

            try (PreparedStatement bookingStatement = conn.prepareStatement(bookingSql);
                 PreparedStatement pickUpStatement = conn.prepareStatement(pickUpSql)) {

                bookingStatement.setString(1, bookingId);
                bookingStatement.setString(2, Login.user_id);
                bookingStatement.setString(3, selectedVehicleId);
                bookingStatement.setString(4, "rental");
                bookingStatement.setTimestamp(5, Timestamp.valueOf(pickupDate));
                bookingStatement.setTimestamp(6, Timestamp.valueOf(dropoffDate));
                bookingStatement.setDouble(7, cost); // placeholder cost
                bookingStatement.executeUpdate();

                pickUpStatement.setString(1, bookingId);
                pickUpStatement.setString(2, pickupLocation.name());
                pickUpStatement.setString(3, dropoffLocation.name());
                pickUpStatement.executeUpdate();

                conn.commit();
                System.out.println("Your booking has been made. Total cost: £" + cost + "\n");
            } catch (SQLException se) {
                conn.rollback();
                throw se;
            }
        } catch (SQLException se) {
            System.out.println("database error has occured: ");
            se.printStackTrace();
        }
    }
}