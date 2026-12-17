package com.teamburnout;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;


public class Database {
    private static final String PROPERTIES_FILE = "database.properties";
    private static final Properties props = new Properties();


    // this will be run the first time the database class is used.
    // it will load the properties file into the props obj before anything tries to read from it

    static {
        try (InputStream in = Database.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)){
            // getResources will just return null instead of throwing when it cant find the file.
            if (in == null) {
                throw new RuntimeException(PROPERTIES_FILE + ": cant find it on the classpath");
            }

            props.load(in);
        } catch (IOException e){
            throw new RuntimeException("Could not load " + PROPERTIES_FILE, e);
        }
    }

    public static Connection getConnection() throws SQLException{
            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String pass = props.getProperty("db.password");

            return DriverManager.getConnection(url, user, pass);
    }

}


