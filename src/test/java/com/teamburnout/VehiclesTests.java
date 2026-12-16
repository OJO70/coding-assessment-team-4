package com.teamburnout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Scanner;
import java.util.UUID;
import org.junit.jupiter.api.Test;

public class VehiclesTests {

    UUID rollsRoyce = UUID.fromString("10000000-0000-0000-0000-000000000006");
    UUID toyota = UUID.fromString("10000000-0000-0000-0000-000000000003");

    @Test
    public void pickingACarReturnsThatCar() {
        // User types 1
        MainMenuParser.stdin = new Scanner("1\n");
        assertEquals(rollsRoyce, Vehicles.chooseAvailableVehicle());
    }

    @Test
    public void numberTooBigIsRejected() {
        // User types 50 (not in the list) and then types 1
        MainMenuParser.stdin = new Scanner("50\n1\n");
        assertEquals(rollsRoyce, Vehicles.chooseAvailableVehicle());
    }

    @Test
    public void onlyLettersIsNotAccepted() {
        // User types abc and nothing else
        MainMenuParser.stdin = new Scanner("abc\n");
        assertThrows(NullPointerException.class, () -> Vehicles.chooseAvailableVehicle());
    }
}