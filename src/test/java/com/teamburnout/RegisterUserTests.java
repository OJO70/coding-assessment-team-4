package com.teamburnout;

import java.util.Locale;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import net.datafaker.Faker;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RegisterUserTests {
    static Faker faker = new Faker(Locale.UK);

    @Test
    void enterInvalidAddress() {
        String[] addresses = {"", faker.lorem().characters(200, 1000)};

        for (String address : addresses) {
            RegisterNewUser.scanner = new Scanner(address + "\n");

            assertEquals(null, RegisterNewUser.registerAddress());
        }
    }

    @Test
    void enterValidAddress() {
        String newAddress = faker.address().fullAddress();
        RegisterNewUser.scanner = new Scanner(newAddress + "\n");

        assertEquals(newAddress, RegisterNewUser.registerAddress());
    }
}
