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
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("SELECT * FROM Users WHERE username = ? AND password = ?;");
            statement.setString(1, username);
            statement.setString(2, password);
            ResultSet results = statement.executeQuery();

            System.out.print(results);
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