package com.teamburnout;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class Login {
    public static boolean loginAsAdmin(String username, String password) {
        Properties props = new Properties();

        try (InputStream is = Login.class.getClassLoader().getResourceAsStream("admin.properties")) {
            props.load(is);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return username.equals(props.getProperty("user")) && password.equals(props.getProperty("password"));
    }

    public static boolean loginAsUser(String username, String password) {
        try {
            // Get the number of users with this username and password
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT * FROM Users WHERE username = ? AND password = ?;");
            statement.setString(1, username);
            statement.setString(2, password);
            ResultSet results = statement.executeQuery();

            // Check the number of users
            int userCount = 0;

            while (results.next()) {
                userCount++;
            }

            if (userCount == 1) {
                // If the number of people with this username and password is 1 and only 1
                return true;
            } else if (userCount > 1) {
                // If the number of people with this username and password is greater than 1
                System.out.print("We have got duplicate users.\n");
            }
        } catch (SQLException se) {
            System.out.print("A database error has occurred: ");
            se.printStackTrace();
        } catch (Exception e) {
            System.out.print("An unknown error has occurred: ");
            e.printStackTrace();
        }

        return false;
    }
}