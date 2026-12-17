package com.teamburnout;
import java.util.List;
import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CancelBooking {

    public static Scanner stdin = new Scanner(System.in);

    public static void cancelBooking() {

        // Use Mubin's getBookings for the current user.
        List<String> bookings = ViewBookings.getBookings();

        System.out.println("Would you like to cancel a booking? (Y/N)");
        String confirmation = stdin.nextLine();

        // Exit the method If the user does not want to cancel a booking.
        if (confirmation.equalsIgnoreCase("N")) {
            return;
        } else if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Invalid input.");
            return;
        }

        // Check whether the user has any bookings
        if (bookings.isEmpty()) {
            System.out.println("You have no bookings to cancel.");
            return;
        }

        // Display the bookings
        // for (int i = 0; i < bookings.size(); i++) {
        //     System.out.println((i + 1) + ". " + bookings.get(i));
        // }

        System.out.println("Enter the booking number you want to cancel: ");
        int selection = MainMenuParser.main(bookings.size());

        String selectedBooking = bookings.get(selection - 1);

        // Strips so we just now have the booking ID.
        String bookingID = selectedBooking.split("\n")[0].replace("Booking ID: ", "");

        // Separeted the previous try and catch block into two seperate methods.
        try {
            int rowsUpdated = updateBookingCancellation(bookingID, Login.user_id);

            if (rowsUpdated == 1) {
                System.out.println("Booking successfully cancelled!");
            } else {
                System.out.println("Booking could not be cancelled.");
            }

        } catch (SQLException se) {
            System.out.println("A database error occurred.");
            se.printStackTrace();
        }
    }

    // This updates the row with the cancelled booking
    // and just handles the SQL.
    public static int updateBookingCancellation(String bookingID, String userID)
        throws SQLException {

        Connection conn = Database.getConnection();

        PreparedStatement statement = conn.prepareStatement(
            "UPDATE Bookings SET cancelled = TRUE WHERE booking_id = CAST(? AS UUID) AND user_id = CAST(? AS UUID);"
        );

        statement.setString(1, bookingID);
        statement.setString(2, userID);

        return statement.executeUpdate();
    }
}
