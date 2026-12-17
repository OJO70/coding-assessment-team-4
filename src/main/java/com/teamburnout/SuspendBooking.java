package com.teamburnout;

import java.util.Scanner;

public class SuspendBooking {
    static Scanner scanner = new Scanner(System.in);

    public static void suspendBooking() {
        // Y/N question based on CancelBooking used olivers
        System.out.println("Would you like to suspend a booking? (Y/N)");
        String answer = scanner.nextLine();

        if (!answer.equalsIgnoreCase("Y")) {
            return;
        }
    }
}
