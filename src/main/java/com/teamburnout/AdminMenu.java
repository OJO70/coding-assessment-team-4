package com.teamburnout;

import java.util.Scanner;

public class AdminMenu {
    public static Scanner stdin = new Scanner(System.in);

    public static void main() {
        System.out.print("""
     __,
  .-'  /
.'    /   /`.
|    /   /  |
|    \\__/   |
`.         .'
  `.     .'
    | ][ |
    | ][ |
    | ][ |
    | ][ |
    | ][ |
    | ][ |
    | ][ |
    | ][ |
    | ][ |
  .'  __  `.
  |  /  \\  |
  |  \\__/  |
  `.      .'
    `----'
------------------------------------------------
This ASCII pic can be found at https://asciiart.website/art/3161
------------------------------------------------
                """);
        System.out.printf("You are succesfully logged in as an admin, %s.\nPlease select an option from below:\n", Login.user_name);
        System.out.printf("[1] Search a Vehicle\n\n[2] Browse Vehicles\n\n[3] Make a booking\n\n[4] Manage bookings\n\n[5] Add vehicles\n\n[6] Remove vehicles\n\n[7] Log out\n");

        int choice = MainMenuParser.main(7);

        if (choice == 1) {
            //SearchVehicle.main();
        }
        else if (choice == 2) {
            // Currently just shows the list of vehicles.
            System.out.printf("These are the vehicles that we offer:\n\n");
            BrowseVehicles.printBrowseVehicle(BrowseVehicles.browseVehicle());
            System.out.println("Press the enter button to return to the menu\n\n");
            stdin.nextLine();
            AdminMenu.main();
        }
        else if (choice == 3) {
            //MakeBooking.main();
        }
        else if (choice == 4) {
            // View and manage bookings
            ViewBookings.viewBookings();
            System.out.println("Press the enter button to return to the menu\n\n");
            stdin.nextLine();
            AdminMenu.main();
        }
        else if (choice == 5) {
            // Add vehicles
        }
        else if (choice == 6) {
            // Remove vehicles
            RemoveVehicles.chooseVehicleToRemove();
            System.out.println("Press the enter button to return to the menu\n\n");
            stdin.nextLine();
            AdminMenu.main();
        }
        else {
            //After log out message return the customer user to the main menu.
            System.out.printf("You have been logged out\n\n");
            MainMenu.main();
        }
    }
}
