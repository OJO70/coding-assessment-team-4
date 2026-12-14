package main;
import java.util.Scanner;

public class MainMenuParser {
    public static Scanner stdin = new Scanner(System.in);
    
    public Integer consoleInt() {
        System.out.printf("please enter an int: ");
        while(stdin.hasNext()) {
            
            if (stdin.hasNextInt()) {
                int i = stdin.nextInt();
                stdin.nextLine();
                return i;
            }else {
                System.out.println("Invalid input.");
                stdin.nextLine();
            }
            System.out.printf("please enter a int: ");
        }
        return null;
    }
}
