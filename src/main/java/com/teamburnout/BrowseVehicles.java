package com.teamburnout;
import java.util.ArrayList;
import java.sql.*;

public class BrowseVehicles {
    public static void browseVehicle() {
        // This prints the list of all vehicles.

        try {
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement(
            "SELECT make, model, colour FROM Vehicles;"
        );
         ResultSet results = statement.executeQuery();

         while (results.next()) {
            System.out.println(results.getString("make"));
            System.out.println(results.getString("model"));
            System.out.println(results.getString("colour"));
        }

        } catch (SQLException se) {
            System.out.print("A database error has occurred: ");
            se.printStackTrace();
        }

    }
}
