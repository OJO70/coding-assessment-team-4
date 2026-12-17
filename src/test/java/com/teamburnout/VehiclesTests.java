package com.teamburnout;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Scanner;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

public class VehiclesTests {

    UUID rollsRoyce = UUID.fromString("10000000-0000-0000-0000-000000000006");
    UUID fiesta = UUID.fromString("10000000-0000-0000-0000-000000000001");
    LocalDateTime pickUp = LocalDateTime.of(2026, 12, 23, 9, 0);
    LocalDateTime dropOff = LocalDateTime.of(2026, 12, 24, 9, 0);

    @Test
    public void pickingACarReturnsThatCar() {
        // User types 1
        MainMenuParser.stdin = new Scanner("1\n");
        assertEquals(rollsRoyce, Vehicles.chooseAvailableVehicle(Location.EDINBURGH, pickUp, dropOff));
    }

    @Test
    public void numberTooBigIsRejected() {
        // User types 50 (not in the list) and then types 1
        MainMenuParser.stdin = new Scanner("50\n1\n");
        assertEquals(rollsRoyce, Vehicles.chooseAvailableVehicle(Location.EDINBURGH, pickUp, dropOff));
    }

    @Test
    public void onlyLettersIsNotAccepted() {
        // User types abc and nothing else
        MainMenuParser.stdin = new Scanner("abc\n");
        assertThrows(NullPointerException.class,
                () -> Vehicles.chooseAvailableVehicle(Location.EDINBURGH, pickUp, dropOff));
    }

    @Test
    public void carIsHiddenWhenDatesClash() {
        // Right location but 21 to 22 Dec clashes with the Fiesta's booking (20th to 23rd Dec)
        MainMenuParser.stdin = new Scanner("1\n");
        LocalDateTime clashStart = LocalDateTime.of(2026, 12, 21, 9, 0);
        LocalDateTime clashEnd = LocalDateTime.of(2026, 12, 22, 9, 0);

        assertNotEquals(fiesta, Vehicles.chooseAvailableVehicle(Location.LONDON, clashStart, clashEnd));;
    }

    @Test
    public void carCanBeBookedAgainAfterItsBooking() {
        // Tests that the Fiesta can be booked at its location for 24 to 25 Dec, after its previous booking,
        // showing the same vehicle can have multiple bookings
        MainMenuParser.stdin = new Scanner("1\n");
        LocalDateTime afterStart = LocalDateTime.of(2026, 12, 24, 9, 0);
        LocalDateTime afterEnd = LocalDateTime.of(2026, 12, 25, 9, 0);

        assertEquals(fiesta, Vehicles.chooseAvailableVehicle(Location.LONDON, afterStart, afterEnd));
    }

    @Test
    public void carIsHiddenAtWrongLocation() {
        // Dates are free but the customer is in Edinburgh which isn't the Fiesta's location
        MainMenuParser.stdin = new Scanner("1\n");
        LocalDateTime afterStart = LocalDateTime.of(2026, 12, 24, 9, 0);
        LocalDateTime afterEnd = LocalDateTime.of(2026, 12, 25, 9, 0);

        assertNotEquals(fiesta, Vehicles.chooseAvailableVehicle(Location.EDINBURGH, afterStart, afterEnd));
    }
}
