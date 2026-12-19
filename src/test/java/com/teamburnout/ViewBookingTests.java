package com.teamburnout;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import net.datafaker.Faker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class ViewBookingTests {
    static boolean cancelled = false;
    static double cost = 0.0;
    static String endTime = "";
    static String startTime = "";
    static boolean suspended = false;

    public static String addFakeBooking(String userID, String vehicleID) {
        Faker faker = new Faker(Locale.UK);

        try {
            // Insert a fake user into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO bookings (booking_id, user_id, vehicle_id, start_time, end_time, booking_type, total_booking_cost, suspended, cancelled) VALUES (CAST(? AS UUID), CAST(? AS UUID), CAST(? AS UUID), CAST(? AS TIMESTAMP), CAST(? AS TIMESTAMP), ?, ?, ?, ?);");

            String bookingID = faker.credentials().userId("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
            statement.setString(1, bookingID); // Booking ID
            statement.setString(2, userID); // User ID
            statement.setString(3, vehicleID); // Vehicle ID

            startTime = faker.timeAndDate().past(10, ChronoUnit.WEEKS, "uuuu-MM-dd HH:mm:ss");
            statement.setString(4, startTime); // Start Time

            endTime = faker.timeAndDate().future(10, ChronoUnit.WEEKS, "uuuu-MM-dd HH:mm:ss");
            statement.setString(5, endTime); // End Time

            statement.setString(6, "rental"); // Booking Type

            cost = faker.number().randomDouble(2, 0, 1000);
            statement.setDouble(7, cost); // Total Booking Cost

            suspended = faker.bool().bool();
            statement.setBoolean(8, suspended); // Suspended?

            cancelled = faker.bool().bool();
            statement.setBoolean(9, cancelled); // Cancelled?

            statement.execute();

            conn.close();

            return bookingID;
        } catch (SQLException se) {
            System.out.print("A database error has occurred while adding a fake booking: ");
            se.printStackTrace();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding a fake booking: ");
            e.printStackTrace();
        }

        System.out.println("Something has gone wrong while adding a fake booking.");
        return "";
    }

    public static void addFakeUser() {
        Faker faker = new Faker(Locale.UK);

        try {
            // Insert a fake user into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO users (user_id, name, username, password, address) VALUES (CAST(? AS UUID), ?, ?, ?, ?);");

            Login.user_id = faker.credentials().userId("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
            statement.setString(1, Login.user_id); // User ID

            Login.user_name = faker.name().fullName();
            statement.setString(2, Login.user_name); // Full name

            statement.setString(3, faker.credentials().username()); // Username
            statement.setString(4, faker.credentials().password()); // Password
            statement.setString(5, faker.address().fullAddress()); // Address
            statement.execute();

            conn.close();
        } catch (SQLException se) {
            System.out.print("A database error has occurred while adding a fake user: ");
            se.printStackTrace();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding a fake user: ");
            e.printStackTrace();
        }
    }

    public static String addFakeVehicle() {
        Faker faker = new Faker(Locale.UK);

        try {
            // Insert a fake user into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO vehicles (vehicle_id, make, model, colour, current_location) VALUES (CAST(? AS UUID), ?, ?, ?, ?);");
            String vehicleID = faker.credentials().userId("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
            statement.setString(1, vehicleID); // Vehicle ID
            statement.setString(2, faker.vehicle().make()); // Make
            statement.setString(3, faker.vehicle().model()); // Model
            statement.setString(4, faker.color().name()); // Colour
            statement.setString(5, faker.address().cityName()); // Current Location
            statement.execute();

            conn.close();

            return vehicleID;
        } catch (SQLException se) {
            System.out.print("A database error has occurred while adding a fake vehicle: ");
            se.printStackTrace();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding a fake vehicle: ");
            e.printStackTrace();
        }

        System.out.println("Something has gone wrong while adding a fake vehicle.");
        return "";
    }

    @Test
    void checkValidBookings() {
        addFakeUser();
        String bookingID = addFakeBooking(Login.user_id, addFakeVehicle());

        for (String booking : ViewBookings.getBookings()) {
            System.out.println(booking);

            if (cancelled) {
                assertTrue(booking.contains("This booking has been cancelled"));
            }

            if (suspended) {
                assertTrue(booking.contains("This booking has been suspended"));
            }

            assertTrue(booking.contains(Double.toString(cost)));
            assertTrue(booking.contains(startTime));
            assertTrue(booking.contains(endTime));
        }
    }
}
