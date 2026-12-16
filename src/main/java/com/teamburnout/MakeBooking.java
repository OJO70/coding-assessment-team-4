package com.teamburnout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class MakeBooking {
    public static Scanner stdin = new Scanner(System.in);

    public static void main() {
        // Controls the booking journey
        enterTimeAndDate();
    }

    public static void enterTimeAndDate() {

        // Formats the date and time
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        System.out.println("Please enter your desired pick-up date (DD/MM/YYYY HH:MM):");
        String pickupInput = stdin.nextLine();

        // Parses the user input using the formatter above
        LocalDateTime pickupDate = LocalDateTime.parse(pickupInput, format);

        System.out.println("Please enter your desired drop-off date (DD/MM/YYYY HH:MM):");
        String dropoffInput = stdin.nextLine();

        LocalDateTime dropoffDate = LocalDateTime.parse(dropoffInput, format);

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
