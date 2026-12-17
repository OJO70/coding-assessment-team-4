package com.teamburnout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ViewBookings {
    public static List<String> getBookings() {
        List<String> bookings = new ArrayList<>();

        try {
            // Get the bookings
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT * FROM Bookings INNER JOIN Vehicles ON Bookings.vehicle_id = Vehicles.vehicle_id WHERE user_id = CAST(? AS UUID);");
            statement.setString(1, Login.user_id);
            ResultSet results = statement.executeQuery();

            // Get all the bookings
            while (results.next()) {
                String booking = "Booking ID: " + results.getString("booking_id")
                + "\nBooking Type: " + results.getString("booking_type")
                + "\nStart Time: " + results.getString("start_time")
                + "\nEnd Time: " + results.getString("end_time")
                + "\nMake: " + results.getString("make")
                + "\nModel: " + results.getString("model")
                + "\nTotal Cost: £" + results.getFloat("total_booking_cost");

                if (results.getBoolean("suspended")) {
                    booking += "\nThis booking has been suspended.";
                }

                if (results.getBoolean("cancelled")) {
                    booking += "\nThis booking has been cancelled.";
                }

                // Added some spacing between each booking
                booking += "\n\n---\n\n";

                bookings.add(booking);
            }
        } catch (SQLException se) {
            System.out.print("A database error has occurred: ");
            se.printStackTrace();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred: ");
            e.printStackTrace();
        }

        return bookings;
    }

    public static void viewBookings() {
        System.out.println("\nYour bookings are: ");

        List<String> bookings = getBookings();

        for (int i = 0; i < bookings.size(); i++) {
            System.out.println((i + 1) + ". " + bookings.get(i));
        }
    }
}
