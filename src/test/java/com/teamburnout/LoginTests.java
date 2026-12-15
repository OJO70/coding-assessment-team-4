package com.teamburnout;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.util.Properties;

public class LoginTests {
    private static String username = "";
    private static String password = "";

    void getAdminCredentials() {
        Properties props = new Properties();

        try (InputStream is = Login.class.getClassLoader().getResourceAsStream("admin.properties")) {
            props.load(is);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        username = props.getProperty("user");
        password = props.getProperty("password");
    }

    @Test
    void checkValidLogin() {
        getAdminCredentials();

        assertTrue(Login.loginAsAdmin(username, password));
    }

    @Test
    void checkLoginCases() {
        getAdminCredentials();

        assertFalse(Login.loginAsAdmin(username.toUpperCase(), password));
        assertFalse(Login.loginAsAdmin(username, password.toUpperCase()));
        assertFalse(Login.loginAsAdmin(username.toUpperCase(), password.toUpperCase()));
    }
}