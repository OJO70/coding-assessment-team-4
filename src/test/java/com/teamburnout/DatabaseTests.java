package com.teamburnout;

import net.datafaker.Faker;
import org.junit.jupiter.api.Test;
import org.postgresql.util.PSQLException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class DatabaseTests {
    static Faker faker = new Faker(Locale.UK);

    @Test
    void addNoUserPrimaryKey() {
        try {
            // Insert a fake user into the database.
            Connection conn = Database.getConnection();
            PreparedStatement statement = conn.prepareStatement("INSERT INTO users (name, username, password, address) VALUES (?, ?, ?, ?);");

            statement.setString(1, faker.name().fullName()); // Full name
            statement.setString(2, faker.credentials().username()); // Username
            statement.setString(3, faker.credentials().password()); // Password
            statement.setString(4, faker.address().fullAddress()); // Address

            assertThrows(PSQLException.class, statement::execute);
        } catch (Exception e) {
            System.out.print("An unknown error has occurred while adding no primary key for the table 'users': ");
            e.printStackTrace();
        }
    }
}
