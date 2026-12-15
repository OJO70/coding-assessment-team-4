package com.teamburnout;
import java.util.Scanner;

public class MainMenuParser {
    public static Scanner stdin = new Scanner(System.in);

    // limit: This input permater denotes what the upper integer option limit is.
    public static Integer main(int limit) {
        return consoleInt(limit);
    }
    
    public static Integer consoleInt(int limit) {
        System.out.printf("please enter an int: ");
        while(stdin.hasNext()) {
            
            if (stdin.hasNextInt()) {
                int i = stdin.nextInt();
                stdin.nextLine();
                if (i <= limit && i >= 1) {
                    return i;
                }
            }else {
                System.out.println("Invalid input.");
                stdin.nextLine();
            }
            System.out.printf("please enter a int between 1 - %d:\n", limit);
        }
        return null;
    }
}
