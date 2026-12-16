package com.teamburnout;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SearchVehicles {
    static Scanner scanner = new Scanner(System.in);

    /**
    Searches for a specific make and model of a vehicle
    @param make the make of the vehicle to search for
    @param model the model of the vehicle to search for
     */
    public static List<String[]> searchForMakeAndModel(String make, String model) {
        // Get a list of vehicles that match the description
        List<String[]> vehicles = new ArrayList<>();
        for (String[] vehicle : BrowseVehicles.browseVehicle()) {
            if (vehicle[0].equalsIgnoreCase(make) && vehicle[1].equalsIgnoreCase(model)) {
                vehicles.add(vehicle);
            }
        }

        return vehicles;
    }

    /**
     * Prints out a search for a specific make and model of a vehicle
     */
    public static void printSearchForMakeAndModel() {
        // Get the make of the vehicle that the user is looking for
        System.out.print("Enter the make of the car: ");
        String make = scanner.nextLine();

        // Get the model of the vehicle that the user is looking for
        System.out.print("Enter the model of the car: ");
        String model = scanner.nextLine();

        // Print out every vehicle matching the make and model
        List<String[]> vehicles = searchForMakeAndModel(make, model);
        System.out.printf("\nHere are %d vehicle(s) of this make and model:\n", vehicles.size());
        for (String[] vehicle : vehicles) {
            System.out.printf("Vehicle Make: %s\n", make);
            System.out.printf("Vehicle Model: %s\n", model);
            System.out.printf("Vehicle Colour: %s\n\n", vehicle[2]);
        }
    }
}
