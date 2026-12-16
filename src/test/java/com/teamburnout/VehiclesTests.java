package com.teamburnout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Scanner;
import java.util.UUID;
import org.junit.jupiter.api.Test;

public class VehiclesTests {

    UUID bmw = UUID.fromString("10000000-0000-0000-0000-000000000005");
    UUID toyota = UUID.fromString("10000000-0000-0000-0000-000000000003");

    @Test
    public void pickingACarReturnsThatCar() {
        // User types 1
        MainMenuParser.stdin = new Scanner("1\n");
        assertEquals(bmw, Vehicles.chooseAvailableVehicle());
    }

    @Test
    public void numberTooBigIsRejected() {
        // User types 100 (not in the list), then 1
        MainMenuParser.stdin = new Scanner("100\n1\n");
        assertEquals(bmw, Vehicles.chooseAvailableVehicle());
    }

    @Test
    public void lettersAreRejected() {
        // User types abc (not a number), then 2
        MainMenuParser.stdin = new Scanner("abc\n2\n");
        assertEquals(toyota, Vehicles.chooseAvailableVehicle());
    }
}