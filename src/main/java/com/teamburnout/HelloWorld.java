package com.teamburnout;

import javax.xml.crypto.Data;
import java.sql.Connection;
import java.sql.SQLException;

public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello from a Maven project!");
        
        // testing the database connection
        try (Connection conn = Database.getConnection()) {
            System.out.println("Connected: " + !conn.isClosed());
        } catch (SQLException e){
            e.printStackTrace();
        }
    }
}
