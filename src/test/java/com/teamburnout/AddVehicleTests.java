package com.teamburnout;
import org.junit.jupiter.api.BeforeAll;
import net.datafaker.Faker;

import java.io.PrintStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
public class AddVehicleTests {
    //    will be using fixed names for all test data. and because they never change,
    // it will be easier to find then and delete them so they don't clash with real data.
    private static final String PASSWORD = "test-pass-123";
    private static final String ADMIN = "test_admin_user";
    private static final String CUSTOMER = "test_customer_user";
   // will be using Faker to generate random but realistic data
    private final Faker faker = new Faker();

    private final List<UUID> createdIds = new ArrayList<>();

    // small container for the three things that a vehicle has
    private record FakeVehicle(String make, String model, String colour){}

    // helped methods

    // this will make a random vehicle
    private FakeVehicle fakeVehicle(){
        return new fakeVehicle(
                faker.vehicle().make(),
                faker.vehicle().model(),
                faker.vehicle().color());
    }

    /**
     * this will pretend to be the user typing. Each string the user passes in will be one line typed
     * followed by enter. it will then run addVehicle.main() and return everything that got printed.
     * if a vehicle got added, the id of that vehicle has to be logged so it can be deleted.
     *
     */
    private String run(String... lines){
        Scanner realKeyboard = MainMenu.stdin;
        PrintStream realOutput = System.out;

        //
    }

    // set up

    @BeforeAll
    static void createTestUsers() throws SQLException{
        deleteTestData(); // deletes any leftovers just incase if an earlier run crashed halfway
        addUser(ADMIN, true);
        addUseer(CUSTOMER, false);
    }



}
