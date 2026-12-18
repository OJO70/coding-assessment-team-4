package com.teamburnout;

import com.sun.tools.javac.Main;
import net.datafaker.Faker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.xml.crypto.Data;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class AddVehicleTests {
    private final Faker faker = new Faker(Locale.UK);
    // to store every make the tests will use so the vehicles could be deleted afterwards
    private final List<String> makes  = new ArrayList<>();
    // this is the real keyboard input and it will be put back after each test
    private Scanner originalStdin;

    @BeforeEach
    void saveState(){
        originalStdin = MainMenu.stdin;
    }
    @AfterEach
    void cleanUp() throws SQLException{
        MainMenu.stdin = originalStdin;

        // Planning on giving the makes a unique suffix, so it can only ever delete the te vehicles used for the tests
        try (Connection conn = Database.getConnection()){
            for (String make: makes){
                try(PreparedStatement statement = conn.prepareStatement("DELETE FROM vehicles where make = ?;")){
                    statement.setString(1, make);
                    statement.execute();
                }
            }
        }
        makes.clear();
    }

    // Helper methods

    private String newMake(){
    String make = faker.vehicle().make() + " " + UUID.randomUUID().toString().substring(0,8);
    makes.add(make);
    return make;
    }

    // this is for feeding texts to add vehicle to imitate how an admin would do it.
    private static void input(String text){
        MainMenu.stdin = new Scanner(text);
    }
    // for returning the vehicle details
    private List<String[]> findVehicles(String make) throws SQLException{
        List<String []> vehicles = new ArrayList<>();

        try (Connection conn = Database.getConnection();
        PreparedStatement statement = conn.prepareStatement("SELECT vehicle_id, make, model, colour, current_location FROM vehicles WHERE make = ?;")){
            statement.setString(1, make);

            try(ResultSet results = statement.executeQuery()){
                while (results.next()){
                    vehicles.add(new String[] {
                        results.getString("vehicle_id"),
                        results.getString("make"),
                        results.getString("model"),
                        results.getString("colour"),
                        results.getString("current_location")
                    });
                }
            }
        }
        return vehicles;
    }

    // adding a vehicle

    @Test
    void vehicleIsAddedWithCorrectDetails() throws Exception{
        String make = newMake();
        String model = faker.vehicle().model();
        String colour = faker.color().name();
        input(make + "\n" + model + "\n" + colour + "\ncardiff\ny\n");
        // this looks hideous but its for the input that an admin would normally add,
        // and because each input is written in a new line, i have to add all these "\n" for new lines
        AddVehicle.main();

        List<String []> retrieved = findVehicles(make);
        assertEquals(1, retrieved.size());
        assertEquals(make, retrieved.get(0)[1]);
        assertEquals(model, retrieved.get(0)[2]);
        assertEquals(colour, retrieved.get(0)[3]);
        assertEquals("CARDIFF", retrieved.get(0)[4]);

    }
    @Test
    void spcaesAreTrimmed() throws Exception{
        String make = newMake();

        input("   " + make + "     \n Golf   \n  Blue  \n London  \nY\n");
        // just playing around with spaces to test it trims spaces around inputs
        AddVehicle.main();
        List<String []> retrieved = findVehicles(make);
        assertEquals(1, retrieved.size());
        assertEquals("Golf", retrieved.get(0)[2]);
        assertEquals("Blue", retrieved.get(0)[3]);
        assertEquals("LONDON", retrieved.get(0)[4]);
    }
    @Test
    void newVehicleGetsAValidUniqueId() throws Exception {
        String firstMake = newMake();
        String secondMake = newMake();

        input(firstMake + "\nFiesta\nRed\ncardiff\ny\n");
        AddVehicle.main();
        input(secondMake + "\nCorsa\nBlue\ncardiff\ny\n");
        AddVehicle.main();

        String firstId = findVehicles(firstMake).get(0)[0];
        String secondId = findVehicles(secondMake).get(0)[0];

        // Both should parse as UUIDs and be different from each other
        UUID.fromString(firstId);
        UUID.fromString(secondId);
        assertNotEquals(firstId, secondId);
    }
    @Test
    void everyLocationCanBeUsed() throws Exception {
        for (Location location : Location.values()) {
            String make = newMake();

            input(make + "\nModel\nColour\n" + location.name().toLowerCase() + "\ny\n");
            AddVehicle.main();

            List<String[]> found = findVehicles(make);
            assertEquals(1, found.size());
            assertEquals(location.name(), found.get(0)[4]);
        }
    }
    @Test
    void addedVehicleShowsUpWhenBrowsing() throws Exception {
        String make = newMake();

        input(make + "\nFiesta\nRed\ncardiff\ny\n");
        AddVehicle.main();

        boolean listed = false;
        for (String[] vehicle : BrowseVehicles.browseVehicle()) {
            if (vehicle[0].equals(make)) {
                listed = true;
            }
        }
        assertTrue(listed);
    }
    // cancelling
    // making sure that if the admin input N at the end then the vehicle shouldn't get added

    @Test
    void answeringNoDoesNotAddTheVehicle() throws Exception{
        String make = newMake();
        input(make + "\nFiesta\nRed\nCardiff\nn\n");
        AddVehicle.main();
        assertEquals(0, findVehicles(make).size());
    }
    @Test
    void anythingOtherThanYDoesNotAddTheVehicle() throws Exception{
        String make = newMake();
        input(make + "\nFiesta\nBlue\nCardiff\nMaybe\n");
        AddVehicle.main();
        assertEquals(0,findVehicles(make).size());
    }



}
