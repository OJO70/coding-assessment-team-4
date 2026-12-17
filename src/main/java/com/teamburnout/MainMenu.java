package com.teamburnout;

import java.util.Scanner;

import com.teamburnout.MainMenuParser;

public class MainMenu {
    public static Scanner stdin = new Scanner(System.in);

    public static void main() {
        while(true) {
            System.out.print("""
                     | |__  _   _ _ __ _ __   ___  _   _| |_
                     | '_ \\| | | | '__| '_ \\ / _ \\| | | | __|
                     | |_) | |_| | |  | | | | (_) | |_| | |_
                     |_.__/ \\__,_|_|  |_| |_|\\___/ \\__,_|\\__|
                    """);
            System.out.print("Welcome to Burnout vehicle rentals!\nPlease select an option from the main menu:\n");
            System.out.print("[1] Login\n\n[2] Register\n\n[3] Exit\n");

            int choice = MainMenuParser.main(3);

            if (choice == 1) {
                while (true) {
                  System.out.print("Enter your username: ");
                  String username = stdin.nextLine();
                  System.out.print("Enter your password: ");
                  String password = stdin.nextLine();

                  if (Login.loginAsAdmin(username, password)) {
                      // If the user successfully logs in as an admin
                       AdminMenu.main();
                      break;
                  } else if (Login.loginAsUser(username, password)) {
                      // If the user successfully logs in as a customer
                      LoggedInMenu.main();
                      break;
                  } else {
                      // If the user fails to log in
                      System.out.print("The username or password is incorrect.\n");
                  }
                }
            } else if (choice == 2) {
                // Register a new user
                RegisterNewUser.register();
            } else {
                System.out.print("Thank you for using our services!\nGoodbye!\n");
                break;

            }
        }
    }
}
