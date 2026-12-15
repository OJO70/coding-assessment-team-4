package com.teamburnout;

import java.io.InputStream;
import java.util.Properties;

public class Login {
    public static boolean loginAsAdmin(String username, String password) {
        Properties props = new Properties();

        try (InputStream is = Login.class.getClassLoader().getResourceAsStream("admin.properties")) {
            props.load(is);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return username.equals(props.getProperty("user")) && password.equals(props.getProperty("password"));
    }
}