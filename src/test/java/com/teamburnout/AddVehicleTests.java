//package com.teamburnout;
//import org.junit.jupiter.api.BeforeAll;
//
//import java.sql.SQLException;
//
//import static org.junit.jupiter.api.Assertions.*;
//public class AddVehicleTests {
//    //    will be using fixed names for all test data. and because they never change,
//    // it will be easier to find then and delete them so they don't clash with real data.
//    private static final String PASSWORD = "test-pass-123";
//    private static final String ADMIN = "test_admin_user";
//    private static final String CUSTOMER = "test_customer_user";
//   // will be using Faker to generate random but realistic data
////    private final faker = new Faker();
//
//    // Helper Methods
//
//    /**
//     * This pretends to be the user typing. Each string it passes will be one line typed
//     * followed by the enter button.
//     * it will run AddVehicle.main() and return everything it prints
//     */
//    private String run(String ... lines){
//
//    }
//
//    // set up
//
//    @BeforeAll
//    static void createTestUsers() throws SQLException{
//        deleteTestData(); // deletes any leftovers just incase if an earlier run crashed halfway
//        addUser(ADMIN, true);
//        addUseer(CUSTOMER, false);
//    }
//
//
//
//}
