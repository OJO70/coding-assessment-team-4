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
        System.out.print("[1] Search a Vehicle\n\n[2] Browse Vehicles\n\n[3] Make a booking\n\n[4] Manage bookings\n\n[5] Add vehicles\n\n[6] Remove vehicles\n\n[7] Log out\n");

        int choice = MainMenuParser.main(7);

        if (choice == 1) {
            // Search for vehicles with a specific make and model
            SearchVehicles.printSearchForMakeAndModel();
            System.out.println("Press the enter button to return to the menu\n\n");
            stdin.nextLine();
            main();
        }
        else if (choice == 2) {
            // Browse vehicles
            System.out.print("These are the vehicles that we offer:\n\n");
            BrowseVehicles.printBrowseVehicle(BrowseVehicles.browseVehicle());
            System.out.print("Press the enter button to return to the menu\n\n");
            stdin.nextLine();
            main();
        }
        else if (choice == 3) {
            // Make a booking
            MakeBooking.main();
            System.out.println("Press the enter button to return to the menu\n\n");
            stdin.nextLine();
            main();
        }
        else if (choice == 4) {
            // View and manage bookings
            ViewBookings.viewBookings();
            CancelBooking.cancelBooking();
            SuspendBooking.suspendBooking();
            ChangeBookingDateTime.changeBookingDateTime();
            System.out.print("Press the enter button to return to the menu\n\n");
            stdin.nextLine();
            main();
        }
        else if (choice == 5) {
            // Add a vehicle
            AddVehicle.main();
            System.out.println("Press the enter button to return to the menu\n\n");
            stdin.nextLine();
            main();
        }
        else if (choice == 6) {
            // Remove vehicles
            RemoveVehicles.chooseVehicleToRemove();
            System.out.println("Press the enter button to return to the menu\n\n");
            stdin.nextLine();
            main();
        }
        else {
            //After log out message return the customer user to the main menu.
            System.out.print("You have been logged out\n\n");
            MainMenu.main();
        }
    }
}
