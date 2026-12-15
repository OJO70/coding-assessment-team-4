package com.teamburnout;

import java.util.Scanner;

import com.teamburnout.MainMenuParser;

public class MainMenu {
    public static Scanner stdin = new Scanner(System.in);

    public static void main() {
        System.out.print(" | |__  _   _ _ __ _ __   ___  _   _| |_\n" +
                " | '_ \\| | | | '__| '_ \\ / _ \\| | | | __|\n" +
                " | |_) | |_| | |  | | | | (_) | |_| | |_\n" +
                " |_.__/ \\__,_|_|  |_| |_|\\___/ \\__,_|\\__|\n");
        System.out.print("Welcome to Burnout vehicle rentals!\nPlease select an option from the main menu:\n");
        System.out.print("[1] Login\n\n[2] Register\n\n[3] Exit\n");

        int choice = MainMenuParser.main(3);

        if (choice == 1) {
            //Login.main();
        }
        else if (choice == 2) {
            //Register.main();
        }
        else {
            System.out.print("Thank you for using our services!\nGoodbye!\n");
        }
    }


}
