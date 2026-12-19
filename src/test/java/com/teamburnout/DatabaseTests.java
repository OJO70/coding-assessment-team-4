package com.teamburnout;

import net.datafaker.Faker;
import org.junit.jupiter.api.Test;
import org.postgresql.util.PSQLException;

import javax.swing.text.View;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class DatabaseTests {
    static Faker faker = new Faker(Locale.UK);

    @Test
    void addDuplicateBookingID() {
        List<String> ids = new ArrayList<>();

        try {
            // Get every booking ID from the database
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT booking_id FROM bookings;");
            ResultSet results = statement.executeQuery();

            // Add them to a list
            while (results.next()) {
                ids.add(results.getString("booking_id"));
            }

            for (String id : ids) {
                // Try to add these IDs to a database
                statement = conn.prepareStatement("INSERT INTO bookings (booking_id, user_id, vehicle_id, start_time, end_time, booking_type, total_booking_cost) VALUES (CAST(? AS UUID), ?, ?, ?, ?, ?, ?);");

                statement.setString(1, id); // Booking ID
                ViewBookingTests.addFakeUser();
                statement.setString(2, Login.user_id); // User ID
                String vehicle = ViewBookingTests.addFakeVehicle();
                statement.setString(3, vehicle); // Vehicle ID
                statement.setString(4, faker.timeAndDate().past(10, ChronoUnit.WEEKS, "uuuu-MM-dd HH:mm:ss")); // Start Time
                statement.setString(5, faker.timeAndDate().future(10, ChronoUnit.WEEKS, "uuuu-MM-dd HH:mm:ss")); // End Time
                statement.setString(6, "rental"); // Booking Type
                statement.setDouble(7, faker.number().randomDouble(2, 0, 1000)); // Total Booking Cost

                assertThrows(PSQLException.class, statement::execute);
            }

            conn.close();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding a duplicate booking ID: ");
            e.printStackTrace();
        }
    }

    @Test
    void addInvalidBookingID() {
        try {
            // Insert an invalid booking ID into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO bookings (booking_id, user_id, vehicle_id, start_time, end_time, booking_type, total_booking_cost) VALUES (CAST(? AS UUID), ?, ?, ?, ?, ?, ?);");

            statement.setString(1, faker.credentials().userId("^[0-9a-fA-F]{0,31}$")); // Booking ID
            ViewBookingTests.addFakeUser();
            statement.setString(2, Login.user_id); // User ID
            String vehicle = ViewBookingTests.addFakeVehicle();
            statement.setString(3, vehicle); // Vehicle ID
            statement.setString(4, faker.timeAndDate().past(10, ChronoUnit.WEEKS, "uuuu-MM-dd HH:mm:ss")); // Start Time
            statement.setString(5, faker.timeAndDate().future(10, ChronoUnit.WEEKS, "uuuu-MM-dd HH:mm:ss")); // End Time
            statement.setString(6, "rental"); // Booking Type
            statement.setDouble(7, faker.number().randomDouble(2, 0, 1000)); // Total Booking Cost

            assertThrows(PSQLException.class, statement::execute);

            conn.close();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding an invalid booking ID: ");
            e.printStackTrace();
        }
    }

    @Test
    void addNoBookingID() {
        try {
            // Insert no booking ID into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO bookings (user_id, vehicle_id, start_time, end_time, booking_type, total_booking_cost) VALUES (?, ?, ?, ?, ?, ?);");

            ViewBookingTests.addFakeUser();
            statement.setString(1, Login.user_id); // User ID
            String vehicle = ViewBookingTests.addFakeVehicle();
            statement.setString(2, vehicle); // Vehicle ID
            statement.setString(3, faker.timeAndDate().past(10, ChronoUnit.WEEKS, "uuuu-MM-dd HH:mm:ss")); // Start Time
            statement.setString(4, faker.timeAndDate().future(10, ChronoUnit.WEEKS, "uuuu-MM-dd HH:mm:ss")); // End Time
            statement.setString(5, "rental"); // Booking Type
            statement.setDouble(6, faker.number().randomDouble(2, 0, 1000)); // Total Booking Cost

            assertThrows(PSQLException.class, statement::execute);

            conn.close();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding no booking ID: ");
            e.printStackTrace();
        }
    }

    @Test
    void addDuplicateUsername() {
        List<String> usernames = new ArrayList<>();

        try {
            // Get every username from the database
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT username FROM users;");
            ResultSet results = statement.executeQuery();

            // Add them to a list
            while (results.next()) {
                usernames.add(results.getString("username"));
            }

            for (String username : usernames) {
                statement = conn.prepareStatement("INSERT INTO users (user_id, name, username, password, address) VALUES (CAST(? AS UUID), ?, ?, ?, ?);");

                statement.setString(1, faker.credentials().userId("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")); // User ID
                statement.setString(2, faker.name().fullName()); // Full name
                statement.setString(3, username); // Username
                statement.setString(4, faker.credentials().password()); // Password
                statement.setString(5, faker.address().fullAddress()); // Address

                assertThrows(PSQLException.class, statement::execute);
            }

            conn.close();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding a duplicate username during unit testing: ");
            e.printStackTrace();
        }
    }

    @Test
    void addDuplicateUserPrimaryKey() {
        List<String> ids = new ArrayList<>();

        try {
            // Get every username from the database
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT user_id FROM users;");
            ResultSet results = statement.executeQuery();

            // Add them to a list
            while (results.next()) {
                ids.add(results.getString("user_id"));
            }

            for (String id : ids) {
                statement = conn.prepareStatement("INSERT INTO users (user_id, name, username, password, address) VALUES (CAST(? AS UUID), ?, ?, ?, ?);");

                statement.setString(1, id); // User ID
                statement.setString(2, faker.name().fullName()); // Full name
                statement.setString(3, faker.credentials().username()); // Username
                statement.setString(4, faker.credentials().password()); // Password
                statement.setString(5, faker.address().fullAddress()); // Address

                assertThrows(PSQLException.class, statement::execute);
            }

            conn.close();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding a duplicate primary key for the table 'users': ");
            e.printStackTrace();
        }
    }

    @Test
    void addInvalidUserPrimaryKey() {
        try {
            // Insert a fake user with an invalid primary key into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO users (user_id, name, username, password, address) VALUES (CAST(? AS UUID), ?, ?, ?, ?);");

            statement.setString(1, faker.credentials().userId("^[0-9a-fA-F]{0,31}$")); // User ID
            statement.setString(2, faker.name().fullName()); // Full name
            statement.setString(3, faker.credentials().username()); // Username
            statement.setString(4, faker.credentials().password()); // Password
            statement.setString(5, faker.address().fullAddress()); // Address

            assertThrows(PSQLException.class, statement::execute);

            conn.close();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding an invalid primary key for the table 'users': ");
            e.printStackTrace();
        }
    }

    @Test
    void addNoUserPrimaryKey() {
        try {
            // Insert a fake user with no primary key into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO users (name, username, password, address) VALUES (?, ?, ?, ?);");

            statement.setString(1, faker.name().fullName()); // Full name
            statement.setString(2, faker.credentials().username()); // Username
            statement.setString(3, faker.credentials().password()); // Password
            statement.setString(4, faker.address().fullAddress()); // Address

            assertThrows(PSQLException.class, statement::execute);
            conn.close();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding no primary key for the table 'users': ");
            e.printStackTrace();
        }
    }

    @Test
    void addDuplicateVehicleID() {
        List<String> ids = new ArrayList<>();

        try {
            // Get every vehicle ID from the database
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT vehicle_id FROM vehicles;");
            ResultSet results = statement.executeQuery();

            // Add them to a list
            while (results.next()) {
                ids.add(results.getString("vehicle_id"));
            }

            for (String id : ids) {
                // Try to add these IDs to a database
                statement = conn.prepareStatement("INSERT INTO vehicles (vehicle_id, make, model, colour, current_location) VALUES (CAST(? AS UUID), ?, ?, ?, ?);");

                statement.setString(1, id); // Vehicle ID
                String make = faker.vehicle().make();
                statement.setString(2, make); // Make
                statement.setString(3, faker.vehicle().model(make)); // Model
                statement.setString(4, faker.color().name()); // Colour
                statement.setString(5, faker.address().cityName()); // Current Location

                assertThrows(PSQLException.class, statement::execute);
            }

            conn.close();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding a duplicate vehicle ID: ");
            e.printStackTrace();
        }
    }

    @Test
    void addInvalidVehicleID() {
        try {
            // Insert an invalid vehicle ID into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO vehicles (vehicle_id, make, model, colour, current_location) VALUES (CAST(? AS UUID), ?, ?, ?, ?);");

            statement.setString(1, faker.credentials().userId("^[0-9a-fA-F]{0,31}$")); // Vehicle ID
            String make = faker.vehicle().make();
            statement.setString(2, make); // Make
            statement.setString(3, faker.vehicle().model(make)); // Model
            statement.setString(4, faker.color().name()); // Colour
            statement.setString(5, faker.address().cityName()); // Current Location

            assertThrows(PSQLException.class, statement::execute);

            conn.close();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding an invalid vehicle ID: ");
            e.printStackTrace();
        }
    }

    @Test
    void addNoVehicleID() {
        try {
            // Insert no vehicle ID into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO vehicles (make, model, colour, current_location) VALUES (?, ?, ?, ?);");

            String make = faker.vehicle().make();
            statement.setString(1, make); // Make
            statement.setString(2, faker.vehicle().model(make)); // Model
            statement.setString(3, faker.color().name()); // Colour
            statement.setString(4, faker.address().cityName()); // Current Location

            assertThrows(PSQLException.class, statement::execute);

            conn.close();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding no vehicle ID: ");
            e.printStackTrace();
        }
    }
}
