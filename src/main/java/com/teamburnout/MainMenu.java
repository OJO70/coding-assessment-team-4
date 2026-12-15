package com.teamburnout;

import java.util.Scanner;

import com.teamburnout.MainMenuParser;

public class MainMenu {
    public static Scanner stdin = new Scanner(System.in);

    public static void main() {
        System.out.printf("Welcome to Burnout vehicle rentals!\nPlease select an option from the main menu:\n");
        System.out.printf("[1] Login\n\n[2] Register\n\n[3] Exit\n");

        int choice = MainMenuParser.main(3);

        if (choice == 1) {
            //Login.main();
        }
        else if (choice == 2) {
            //Register.main();
        }
        else {
            System.out.printf("Thank you for using our services!\nGoodbye!\n");
        }
    }


}
