package com.teamburnout;

import java.util.List;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ChangeBookingDateTime {

    public static Scanner stdin = new Scanner(System.in);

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
    }
    
}
