package com.teamburnout;

import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SuspendBooking {
    static Scanner scanner = new Scanner(System.in);

    public static void suspendBooking() {
        // Y/N question and if statemnt based on cancelbooking used olivers
        System.out.println("Would you like to suspend a booking? (Y/N)");
        String answer = scanner.nextLine();

        if (!answer.equalsIgnoreCase("Y")) {
            return;
        }
        List<UUID> bookingIds = new ArrayList<>();

        try (Connection connection = Database.getConnection()) {
            // get the users bookings
            String findSql = "SELECT * FROM Bookings WHERE user_id = ? AND suspended = FALSE AND cancelled = FALSE";
            PreparedStatement findBookings = connection.prepareStatement(findSql);
            findBookings.setObject(1, UUID.fromString(Login.user_id));
            ResultSet results = findBookings.executeQuery();

            // show each booking with a number and save its id
            int number = 1;
            while (results.next()) {
                UUID id = results.getObject("booking_id", UUID.class);
                String start = results.getString("start_time");
                String end = results.getString("end_time");

                bookingIds.add(id);
                System.out.println(number + ". " + start + " to " + end);
                number++;
            }
            //stop if no bookinga
            if (bookingIds.isEmpty()){
                System.out.println("You have no bookings to suspend. ");
                return;
            }
            // the user picks a number
            System.out.println("Enter the booking number you want to suspend: ");
            int userChoice = MainMenuParser.main(bookingIds.size());
            UUID bookingId = bookingIds.get(userChoice - 1);

            // suspend the picked booking
            String suspendSql = "UPDATE Bookings SET suspended = TRUE WHERE booking_id = ?";
            PreparedStatement suspend = connection.prepareStatement(suspendSql);
            suspend.setObject(1, bookingId);
            suspend.executeUpdate();
            System.out.println("\nYour booking has been suspended.\n");
        
        } catch (Exception exception) {
            System.out.println("Something went wrong: " + exception.getMessage());

        }
        
    }
}

