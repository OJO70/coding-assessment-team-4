package com.teamburnout;

import java.util.List;
import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ChangeBookingDateTime {

    public static Scanner stdin = new Scanner(System.in);

    private static LocalDateTime newPickupDate;
    private static LocalDateTime newDropoffDate;

    public static void changeBookingDateTime() {

        // Retrieve the current user's bookings
        List<String> bookings = ViewBookings.getBookings();

        // Check whether the user has any bookings
        if (bookings.isEmpty()) {
            System.out.println("You have no bookings to amend.");
            return;
        }

        // Ask whether the user wants to amend a booking
        System.out.println("Would you like to change the date and time of a booking? (Y/N)");
        String confirmation = stdin.nextLine();

        if (confirmation.equalsIgnoreCase("N")) {
            return;
        } else if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Invalid input.");
            return;
        }

        // Ask which booking to amend
        System.out.println("Enter the booking number you want to amend:");
        int selection = MainMenuParser.main(bookings.size());

        String selectedBooking = bookings.get(selection - 1);

        // Extract the booking ID
        String bookingID = selectedBooking.split("\n")[0]
                .replace("Booking ID: ", "");

        // Get the new date and time for the user.
        enterNewDateTime();

        try {
            String vehicleID = getVehicleID(bookingID);

            if (vehicleID == null) {
                System.out.println("Booking could not be found.");
                return;
            }

            // Check whether the vehicle is available for the new dates
            boolean available = Vehicles.isVehicleAvailable(
                vehicleID,
                bookingID,
                newPickupDate,
                newDropoffDate
            );

            if (!available) {
                System.out.println("Vehicle unavailable for the requested dates.");
                return;
            }

            System.out.println("Vehicle is available for the new dates!");

            int rowsUpdated = saveBookingDateTime(bookingID);

            if (rowsUpdated == 1) {
                System.out.println("Booking dates successfully updated!");
            } else {
                System.out.println("Booking could not be updated.");
            }

    } catch (SQLException se) {
        System.out.println("A database error occurred.");
        se.printStackTrace();
    }
    }

    public static void enterNewDateTime() {

        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        while (true) {
            try {
                System.out.println("Enter the new pick-up date (DD/MM/YYYY HH:MM):");
                String pickupInput = stdin.nextLine();

                newPickupDate = LocalDateTime.parse(pickupInput, format);

                System.out.println("Enter the new drop-off date (DD/MM/YYYY HH:MM):");
                String dropoffInput = stdin.nextLine();

                newDropoffDate = LocalDateTime.parse(dropoffInput, format);

                if (!newDropoffDate.isAfter(newPickupDate)) {
                    System.out.println("Drop-off must be after pick-up. Please try again.");
                    continue;
                }

                System.out.println("New dates accepted!");
                break;

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format! Please use DD/MM/YYYY HH:MM.");
            }
        }
    }

    // Get the appropriate Vehicle ID for the booking to check if still avialable.
    public static String getVehicleID(String bookingID) throws SQLException {

        String sql = "SELECT vehicle_id FROM Bookings WHERE booking_id = CAST(? AS UUID) AND user_id = CAST(? AS UUID);";

        try (Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, bookingID);
            statement.setString(2, Login.user_id);

            ResultSet results = statement.executeQuery();

            if (results.next()) {
                return results.getString("vehicle_id");
            }
        }

        return null;
    }

    public static int saveBookingDateTime(String bookingID) throws SQLException {

        // To update the booking after all the validation.
        String sql = "UPDATE Bookings "
                + "SET start_time = ?, end_time = ? "
                + "WHERE booking_id = CAST(? AS UUID) "
                + "AND user_id = CAST(? AS UUID) "
                + "AND cancelled = FALSE;";

        try (Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setTimestamp(1, java.sql.Timestamp.valueOf(newPickupDate));
            statement.setTimestamp(2, java.sql.Timestamp.valueOf(newDropoffDate));
            statement.setString(3, bookingID);
            statement.setString(4, Login.user_id);

            return statement.executeUpdate();
        }
    }
    
}
