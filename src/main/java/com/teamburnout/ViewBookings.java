package com.teamburnout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ViewBookings {
    public static List<String> viewBookings() {
        List<String> bookings = new ArrayList<>();

        try {
            // Get the bookings
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT * FROM Bookings WHERE user_id = CAST(? AS UUID);");
            statement.setString(1, Login.user_id);
            ResultSet results = statement.executeQuery();

            // Get the admin credentials
            while (results.next()) {
                String booking = results.getString("booking_type") + ": " + results.getString("vehicle_id") + " at a cost of £" + results.getFloat("total_booking_cost") + ". ";

                if (results.getBoolean("suspended")) {
                    booking += "This booking has been suspended";
                }

                if (results.getBoolean("cancelled")) {
                    booking += "This booking has been cancelled";
                }

                bookings.add(booking);
            }

            for (String booking : bookings) {
                System.out.println(booking);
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
}
