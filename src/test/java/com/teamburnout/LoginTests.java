package com.teamburnout;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginTests {
    private static String username = "";
    private static String password = "";

    void getAdminCredentials() {
        try {
            // Get the number of users with this username and password
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT * FROM Users WHERE is_admin = true;");
            ResultSet results = statement.executeQuery();

            // Get the admin credentials
            while (results.next()) {
                username = results.getString("username");
                password = results.getString("password");
            }

            conn.close();
        } catch (SQLException se) {
            System.out.print("A database error has occurred: ");
            se.printStackTrace();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred: ");
            e.printStackTrace();
        }
    }

    @Test
    void checkValidLogin() {
        getAdminCredentials();

        assertTrue(Login.loginAsAdmin(username, password));
        assertTrue(Login.loginAsUser(username, password));
    }

    @Test
    void checkLoginCases() {
        getAdminCredentials();

        assertFalse(Login.loginAsAdmin(username.toUpperCase(), password));
        assertFalse(Login.loginAsAdmin(username, password.toUpperCase()));
        assertFalse(Login.loginAsAdmin(username.toUpperCase(), password.toUpperCase()));
    }
}