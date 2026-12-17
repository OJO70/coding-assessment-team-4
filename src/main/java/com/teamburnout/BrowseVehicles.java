package com.teamburnout;
import java.util.ArrayList;
import java.sql.*;

public class BrowseVehicles {
    public static ArrayList<String[]>  browseVehicle() {
        // This returns the list of all vehicles.
        ArrayList<String[]> vehicles = new ArrayList<>();
        try {
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement(
            "SELECT make, model, colour FROM Vehicles;"
        );
         ResultSet results = statement.executeQuery();  

         while (results.next()) {
            String[] vehicle = {
            results.getString("make"),
            results.getString("model"),
            results.getString("colour")
            };

            // Add each database row to a new row in the Array list.
            vehicles.add(vehicle);
        }

        // for (String[] x : vehicles) {
        //     System.out.println(x[0]);
        //     System.out.println(x[1]);
        //     System.out.println(x[2]);
        //     System.out.println();
        // }
        // Commented out because this method can just return each vehicle:
        // e.g. String[] firstVehicle = vehicles.get(0);
        // System.out.println(firstVehicle[0]);

        } catch (SQLException se) {
            System.out.print("A database error has occurred: ");
            se.printStackTrace();
        }

        return vehicles;
    }

    // This method now enables the numbered printing of the array list.
    public static void printBrowseVehicle(ArrayList<String[]> vehicles) {
        for (int i = 0; i < vehicles.size(); i++) {

        String[] vehicle = vehicles.get(i);

        System.out.println("Vehicle " + (i + 1));

        System.out.println(vehicle[0]);
        System.out.println(vehicle[1]);
        System.out.println(vehicle[2]);

        System.out.println();
        }
    }

    // Both methods can used in tandem: BrowseVehicles.printBrowseVehicle(BrowseVehicles.browseVehicle());
    // Which will return the full lsit.
}
