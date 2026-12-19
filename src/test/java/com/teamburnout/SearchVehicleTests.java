package com.teamburnout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import net.datafaker.Faker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class SearchVehicleTests {
    static Faker faker = new Faker(Locale.UK);

    public static void addFakeVehicleWithMakeAndModel(String make, String model) {
        try {
            // Insert a fake user into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO vehicles (vehicle_id, make, model, colour, current_location) VALUES (CAST(? AS UUID), ?, ?, ?, ?);");
            String vehicleID = faker.credentials().userId("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
            statement.setString(1, vehicleID); // Vehicle ID
            statement.setString(2, make); // Make
            statement.setString(3, model); // Model
            statement.setString(4, faker.color().name()); // Colour
            statement.setString(5, faker.address().cityName()); // Current Location
            statement.execute();

            conn.close();
        } catch (SQLException se) {
            System.out.print("A database error has occurred while adding a fake vehicle: ");
            se.printStackTrace();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding a fake vehicle: ");
            e.printStackTrace();
        }
    }

    @Test
    void checkVehicleMakesAndModels() {
        // Generate a make, a model, and the number of vehicles to create
        String make = faker.vehicle().make();
        String model = faker.vehicle().model();
        int vehicleCount = faker.number().numberBetween(0, 100);

        // Generate the vehicles
        for (int i = 0; i < vehicleCount; i++) {
            addFakeVehicleWithMakeAndModel(make, model);
        }

        List<String[]> vehicles = SearchVehicles.searchForMakeAndModel(make, model);

        // Check that the vehicles are correct
        assertEquals(vehicles.size(), vehicleCount);

        for (String[] vehicle : vehicles) {
            assertEquals(vehicle[0].toLowerCase(), make.toLowerCase());
            assertEquals(vehicle[1].toLowerCase(), model.toLowerCase());
        }
    }
}
