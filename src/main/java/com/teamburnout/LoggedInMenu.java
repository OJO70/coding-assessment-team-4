package com.teamburnout;

import java.util.Scanner;

public class LoggedInMenu {
    public static Scanner stdin = new Scanner(System.in);

    public static void main() {
        System.out.print("""
            _____________
         .-'             '-.
       .'                   '.
      /                       \\
     /                         \\
    |       ___       ___       |
    |      /   \\     /   \\      |
    |      \\___/     \\___/      |
    |                           |
    |             |             |
    |            / \\            |
    |                           |
    |        \\_________/        |
     \\                         /
      '.                     .'
        '-._______________.-'
             |         |
             |         |
         ____|         |____
      .-'                   '-.
    .'                         '.
   /                             \\
  /                               \\
 /                                 \\
/___________________________________\\
                """);
        while (true) {
            System.out.printf("You are succesfully logged in, %s.\nPlease select an option from below:\n", Login.user_name);
            System.out.printf("[1] Search a Vehicle\n\n[2] Browse Vehicles\n\n[3] Make a booking\n\n[4] Manage bookings\n\n[5] Log out\n");

            int choice = MainMenuParser.main(5);

            if (choice == 1) {
                //SearchVehicle.main();
            }
            else if (choice == 2) {
                System.out.printf("These are the vehicles that we offer:\n\n");
                BrowseVehicles.printBrowseVehicle(BrowseVehicles.browseVehicle());
                System.out.println("Press the enter button to return to the menu\n\n");
                stdin.nextLine();
                // Currently jsut shows the list of vehicvles.
            }
            else if (choice == 3) {
                // Make a booking
                MakeBooking.main();
                System.out.println("Press the enter button to return to the menu\n\n");
                stdin.nextLine();
            }
            else if (choice == 4) {
                // View and manage bookings
                ViewBookings.viewBookings();
                CancelBooking.cancelBooking();
                System.out.println("Press the enter button to return to the menu\n\n");
                stdin.nextLine();
            }
            else {
                //After log out message return the customer user to the main menu.
                System.out.printf("You have been logged out\n\n");
                break;
            }
        }
    }
}
