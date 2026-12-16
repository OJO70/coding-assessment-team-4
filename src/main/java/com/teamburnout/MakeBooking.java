package com.teamburnout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class MakeBooking {
    public static Scanner stdin = new Scanner(System.in);

    private static LocalDateTime pickupDate;
    private static LocalDateTime dropoffDate;

    public static void main() {
        // Controls the booking journey
        enterTimeAndDate();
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
    }

    public static void selectAvailableVehicle() {
        // Allows the user to select a vehicle.
    }

    public static void confirmBooking() {
        // Displays booking details for confirmation.
    }

    public static void saveBooking() {
        // Saves the booking to PostgreSQL.
        // All the SQL will be defined here.
    }
}
