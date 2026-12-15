package com.teamburnout;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Scanner;

public class MainMenuParserTest {

    @Test
    public void correctParserTest() throws Exception {

        // Simulate the user typing 3
        MainMenuParser.stdin = new Scanner("3\n");

        // Call the parser with an upper limit of 4
        Integer result = MainMenuParser.consoleInt(4);

        // Check that the returned value is 3
        assertEquals(3, result);
    }

    @Test
    public void LowerBoundry() throws Exception {

        MainMenuParser.stdin = new Scanner("1\n");

        Integer result = MainMenuParser.consoleInt(4);

        assertEquals(1, result);
    }

    @Test
    public void UpperBoundry() throws Exception {

        MainMenuParser.stdin = new Scanner("5\n");

        Integer result = MainMenuParser.consoleInt(5);

        assertEquals(5, result);
    }

    @Test
    public void InputTooHighTest() {

        MainMenuParser.stdin = new Scanner("9\n");

        Integer result = MainMenuParser.consoleInt(4);

        assertNull(result);
    }

    @Test
    public void InputTooLowTest() {

        MainMenuParser.stdin = new Scanner("-1\n");

        Integer result = MainMenuParser.consoleInt(4);

        assertNull(result);
    }

    @Test
    public void InputCorrectOnSecondTry() {
        // The \n simulates a second input 
        MainMenuParser.stdin = new Scanner("-1\n3\n");

        Integer result = MainMenuParser.consoleInt(4);

        assertEquals(3, result);
    }

    @Test
    public void InputCorrectOnThirdTry() {
        // The \n simulates a second input 
        MainMenuParser.stdin = new Scanner("-1\ndog\n2\n");

        Integer result = MainMenuParser.consoleInt(8);

        assertEquals(2, result);
    }

}