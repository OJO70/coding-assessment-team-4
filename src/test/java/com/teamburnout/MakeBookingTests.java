package com.teamburnout;

import com.sun.tools.javac.Main;
import net.datafaker.Faker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.timeout.PreemptiveTimeoutUtils;

import javax.xml.crypto.Data;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PipedInputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Scanner;
import java.util.UUID;


import static org.junit.jupiter.api.Assertions.*;

public class MakeBookingTests {
    private final Faker faker = new Faker(Locale.UK);

    // The real values are put back after each test
    private Scanner originalStdin;
    private String originalUserId;
    private Scanner originalParserStdin;

    @BeforeEach
    void saveState(){
        originalStdin = MakeBooking.stdin;
        originalParserStdin = MainMenuParser.stdin;
        originalUserId = Login.user_id;
    }

    @AfterEach
    void restoreState(){
        MakeBooking.stdin = originalStdin;
        MainMenuParser.stdin = originalParserStdin;
        Login.user_id = originalUserId;
    }

    // methods to help with the tests

    private static LocalDateTime date(int day, int hour){
        return LocalDateTime.of(2027, 1, day, hour,0);
    }
    // this will basically feed texts to Makebooking as if the user had typed it
    private static void input(String text){
        Scanner scanner = new Scanner(text);
        MakeBooking.stdin = scanner;
        MainMenuParser.stdin = scanner;
    }
    // this is for reading and writing Makebooking's private static fields
    private static Object get(String fieldName) throws Exception{
        Field field = MakeBooking.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(null);
    }
    private static void set(String fieldName, Object value) throws Exception{
        Field field = MakeBooking.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, value);
    }
    private String addFakerUser() throws SQLException{
        String userId = UUID.randomUUID().toString();
        try (Connection conn = Database.getConnection();
             PreparedStatement statement = conn.prepareStatement("INSERT INTO users (user_id, name, username, password, address) " +
                     "VALUES (CAST(? AS UUID), ?, ?, ?, ?)")){
            statement.setString(1, userId);
            statement.setString(2, faker.name().fullName());
            statement.setString(3, faker.credentials().username() + userId.substring(0, 8)); // username must be unique
            statement.setString(4, faker.credentials().password());
            statement.setString(5, faker.address().fullAddress());
            statement.execute();
        }
        return userId;
    }
    // to add a vehicle with a unique make so it can spotted in the printed list
    private String addFakeVehicle(String make, Location location) throws SQLException {
        String vehicleId = UUID.randomUUID().toString();

        try (Connection conn = Database.getConnection();
             PreparedStatement statement = conn.prepareStatement("INSERT INTO vehicles (vehicle_id, make, model, colour, current_location) VALUES (CAST(? AS UUID), ?, ?, ?, ?);")) {
            statement.setString(1, vehicleId);
            statement.setString(2, make);
            statement.setString(3, faker.vehicle().model());
            statement.setString(4, faker.color().name());
            statement.setString(5, location.name());
            statement.execute();
        }

        return vehicleId;
    }
    private String uniqueMake(){
        return "TestMake" + UUID.randomUUID().toString().substring(0,8);
    }
    private String addFakeBooking(String userId, String vehicleId, LocalDateTime start, LocalDateTime end, boolean cancelled) throws SQLException {
        String bookingId = UUID.randomUUID().toString();

        try (Connection conn = Database.getConnection();
             PreparedStatement statement = conn.prepareStatement("INSERT INTO Bookings (booking_id, user_id, vehicle_id, booking_type, start_time, end_time, total_booking_cost, suspended, cancelled) VALUES (CAST(? AS UUID), CAST(? AS UUID), CAST(? AS UUID), ?, ?, ?, ?, false, ?);")) {
            statement.setString(1, bookingId);
            statement.setString(2, userId);
            statement.setString(3, vehicleId);
            statement.setString(4, "rental");
            statement.setTimestamp(5, Timestamp.valueOf(start));
            statement.setTimestamp(6, Timestamp.valueOf(end));
            statement.setDouble(7, 50.0);
            statement.setBoolean(8, cancelled);
            statement.execute();
        }

        return bookingId;
    }
    private boolean isListed(String make, Location pickup, LocalDateTime start, LocalDateTime end) throws Exception {
        set("pickupLocation", pickup);
        set("pickupDate", start);
        set("dropoffDate", end);
        set("selectedVehicleId", null);

        input("1\n"); // if anything is liseted, then it should pick the first one
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(captured));
        try {
            MakeBooking.selectAvailableVehicle();
        } finally {
            System.setOut(originalOut);
        }
        return captured.toString().contains(make);
    }
    // testing date and time
    @Test
    void validDatesAreAccepted() throws Exception{
        input("20/12/2030 09:00\n22/12/2030 18:30\n");
        MakeBooking.enterTimeAndDate();
        assertEquals(LocalDateTime.of(2030, 12, 20, 9, 0), get("pickupDate"));
        assertEquals(LocalDateTime.of(2030, 12, 22, 18, 30), get("dropoffDate"));
    }
    @Test
    void dropOffBeforePickUpIsRejected() throws Exception{
        input("22/12/2030 09:00\n20/12/2030 09:00\n"
                + "20/12/2030 09:00\n22/12/2030 09:00\n");

        MakeBooking.enterTimeAndDate();

        assertEquals(LocalDateTime.of(2030, 12, 20, 9, 0), get("pickupDate"));
        assertEquals(LocalDateTime.of(2030, 12, 22, 9, 0), get("dropoffDate"));
    }
    @Test
    void sameDropoffAndPickupTimeIsRejected() throws Exception {
        input("20/12/2030 09:00\n20/12/2030 09:00\n"
                + "20/12/2030 09:00\n21/12/2030 09:00\n");

        MakeBooking.enterTimeAndDate();

        assertEquals(LocalDateTime.of(2030, 12, 21, 9, 0), get("dropoffDate"));
    }
    // location
    @Test
    void locationsAreAcceptedIgnoringCaseAndSpaces() throws Exception {
        input("  cardiff \nLoNdOn\n");

        MakeBooking.enterLocation();

        assertEquals(Location.CARDIFF, get("pickupLocation"));
        assertEquals(Location.LONDON, get("dropoffLocation"));
    }
    @Test
    void invalidLocationsGetASecondChance() throws Exception {
        // Bad pick-up, then a good pick-up with a bad drop-off, then both good
        input("narnia\n"
                + "cardiff\nnarnia\n"
                + "swansea\nglasgow\n");

        MakeBooking.enterLocation();

        assertEquals(Location.SWANSEA, get("pickupLocation"));
        assertEquals(Location.GLASGOW, get("dropoffLocation"));
    }

    // confirmation

    @Test
    void confirmingWithYReturnsTrue() throws Exception {
        set("pickupDate", date(2, 9));
        set("dropoffDate", date(4, 9));
        set("pickupLocation", Location.CARDIFF);
        set("dropoffLocation", Location.LONDON);
        input("y\n");

        assertTrue(MakeBooking.confirmBooking());
    }
    @Test
    void decliningWithNReturnsFalse() throws Exception {
        set("pickupDate", date(2, 9));
        set("dropoffDate", date(4, 9));
        set("pickupLocation", Location.CARDIFF);
        set("dropoffLocation", Location.LONDON);
        input("N\n");

        assertFalse(MakeBooking.confirmBooking());
    }
    // for saving the booking
    @Test
    void savedBookingHasTheCorrectDetails() throws Exception {
        String userId = addFakerUser();
        String vehicleId = addFakeVehicle(uniqueMake(), Location.CARDIFF);

        Login.user_id = userId;
        set("selectedVehicleId", vehicleId);
        set("pickupLocation", Location.CARDIFF);
        set("dropoffLocation", Location.LONDON);
        set("pickupDate", date(2, 9));
        set("dropoffDate", date(6, 9));

        MakeBooking.saveBooking();

        try (Connection conn = Database.getConnection()) {
            String bookingId;

            // The booking itself
            try (PreparedStatement statement = conn.prepareStatement("SELECT * FROM Bookings WHERE vehicle_id = CAST(? AS UUID);")) {
                statement.setString(1, vehicleId);
                try (ResultSet results = statement.executeQuery()) {
                    assertTrue(results.next());
                    bookingId = results.getString("booking_id");
                    assertEquals(userId, results.getString("user_id"));
                    assertEquals("rental", results.getString("booking_type"));
                    assertEquals(Timestamp.valueOf(date(2, 9)), results.getTimestamp("start_time"));
                    assertEquals(Timestamp.valueOf(date(6, 9)), results.getTimestamp("end_time"));
                    assertTrue(results.getDouble("total_booking_cost") > 0);
                    assertFalse(results.getBoolean("cancelled"));
                    assertFalse(results.getBoolean("suspended"));
                    assertFalse(results.next()); // only one booking was created
                }
            }

            // The pick-up and drop-off locations
            try (PreparedStatement statement = conn.prepareStatement("SELECT * FROM pick_up_bookings WHERE booking_id = CAST(? AS UUID);")) {
                statement.setString(1, bookingId);
                try (ResultSet results = statement.executeQuery()) {
                    assertTrue(results.next());
                    assertEquals("CARDIFF", results.getString("pick_up_location"));
                    assertEquals("LONDON", results.getString("drop_off_location"));
                }
            }
        }
    }
    @Test
    void bookedVehicleNoLongerShowsForTheSameDates() throws Exception {
        String make = uniqueMake();
        String userId = addFakerUser();
        String vehicleId = addFakeVehicle(make, Location.CARDIFF);

        assertTrue(isListed(make, Location.CARDIFF, date(2, 9), date(6, 9)));

        Login.user_id = userId;
        set("selectedVehicleId", vehicleId);
        set("pickupLocation", Location.CARDIFF);
        set("dropoffLocation", Location.CARDIFF);
        set("pickupDate", date(2, 9));
        set("dropoffDate", date(6, 9));
        MakeBooking.saveBooking();

        assertFalse(isListed(make, Location.CARDIFF, date(3, 9), date(5, 9)));
    }
}
