package com.teamburnout;

import java.util.Locale;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import net.datafaker.Faker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class RegisterUserTests {
    static Faker faker = new Faker(Locale.UK);

    @Test
    void enterInvalidAddress() {
        String[] addresses = {"", faker.lorem().characters(200, 1000)};

        for (String address : addresses) {
            RegisterNewUser.scanner = new Scanner(address + "\n");

            assertNull(RegisterNewUser.registerAddress());
        }
    }

    @Test
    void enterValidAddress() {
        String newAddress = faker.address().fullAddress();
        RegisterNewUser.scanner = new Scanner(newAddress + "\n");

        assertEquals(newAddress, RegisterNewUser.registerAddress());
    }

    @Test
    void enterInvalidName() {
        String[] names = {"", faker.lorem().characters(50, 100)};

        for (String name : names) {
            RegisterNewUser.scanner = new Scanner(name + "\n");

            assertNull(RegisterNewUser.registerName());
        }
    }

    @Test
    void enterValidName() {
        String newName = faker.name().fullName();
        RegisterNewUser.scanner = new Scanner(newName + "\n");

        assertEquals(newName, RegisterNewUser.registerName());
    }

    @Test
    void enterInvalidPassword() {
        String[] passwords = {"", faker.lorem().characters(50, 100)};

        for (String password : passwords) {
            RegisterNewUser.scanner = new Scanner(password + "\n");

            assertNull(RegisterNewUser.registerPassword());
        }
    }

    @Test
    void enterValidPassword() {
        String newPassword = faker.credentials().password();
        RegisterNewUser.scanner = new Scanner(newPassword + "\n");

        assertEquals(newPassword, RegisterNewUser.registerPassword());
    }
}
