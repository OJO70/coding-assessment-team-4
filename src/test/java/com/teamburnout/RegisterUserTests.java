package com.teamburnout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import net.datafaker.Faker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class RegisterUserTests {
    static Faker faker = new Faker(Locale.UK);

    @Test
    void enterInvalidAddress() {
        String[] addresses = {"", faker.lorem().characters(201, 1000)};

        for (String address : addresses) {
            RegisterNewUser.scanner = new Scanner(address + "\n");

            assertNull(RegisterNewUser.registerAddress());
        }
    }

    @Test
    void enterValidAddress() {
        String newAddress = faker.address().fullAddress();
        RegisterNewUser.scanner = new Scanner(newAddress + "\n");

        assertEquals(newAddress, RegisterNewUser.registerAddress());
    }

    @Test
    void enterInvalidName() {
        String[] names = {"", faker.lorem().characters(51, 100)};

        for (String name : names) {
            RegisterNewUser.scanner = new Scanner(name + "\n");

            assertNull(RegisterNewUser.registerName());
        }
    }

    @Test
    void enterValidName() {
        String newName = faker.name().fullName();
        RegisterNewUser.scanner = new Scanner(newName + "\n");

        assertEquals(newName, RegisterNewUser.registerName());
    }

    @Test
    void enterInvalidPassword() {
        String[] passwords = {"", faker.lorem().characters(51, 100)};

        for (String password : passwords) {
            RegisterNewUser.scanner = new Scanner(password + "\n");

            assertNull(RegisterNewUser.registerPassword());
        }
    }

    @Test
    void enterValidPassword() {
        String newPassword = faker.credentials().password();
        RegisterNewUser.scanner = new Scanner(newPassword + "\n");

        assertEquals(newPassword, RegisterNewUser.registerPassword());
    }

    @Test
    void enterInvalidUsernames() {
        List<String> usernames = new ArrayList<>(List.of(new String[] {"", faker.lorem().characters(51, 100)}));

        try {
            // Get every username from the database
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT username FROM users;");
            ResultSet results = statement.executeQuery();

            // Add them to a list
            while (results.next()) {
                usernames.add(results.getString("username"));
            }

            conn.close();
        } catch (SQLException se) {
            System.out.print("A database error has occurred while retrieving all usernames during unit testing: ");
            se.printStackTrace();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while retrieving all usernames during unit testing: ");
            e.printStackTrace();
        }

        for (String username : usernames) {
            RegisterNewUser.scanner = new Scanner(username + "\n");

            assertNull(RegisterNewUser.registerUsername());
        }
    }

    @Test
    void enterValidUsernames() {
        String newUsername = faker.credentials().username();
        RegisterNewUser.scanner = new Scanner(newUsername + "\n");

        assertEquals(newUsername, RegisterNewUser.registerUsername());
    }
}
