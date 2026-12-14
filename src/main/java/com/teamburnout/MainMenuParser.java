package main.java.com.teamburnout;
import java.util.Scanner;

public class MainMenuParser {
    public static Scanner stdin = new Scanner(System.in);

    public static Integer main(int result) {
        return consoleInt(4);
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
