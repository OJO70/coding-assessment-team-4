package com.teamburnout;
import org.junit.jupiter.api.Test;

import javax.xml.crypto.Data;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DbConnectionsTests {

    private static Properties loadProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream in = DbConnectionsTests.class.getClassLoader().getResourceAsStream("database.properties")){
            assertNotNull(in, "database.properties should be on the classpath");
            props.load(in);
        }
        return props;
    }
    @Test
    void propertiesFileIsOnClassPath() throws IOException{
        assertNotNull(loadProperties());
    }
    @Test
    void propertiesFileHasRequiredKey() throws IOException{
        Properties props = loadProperties();

        for(String key: new String[]{"db.url", "db.user", "db.password"}){
            String value = props.getProperty(key);
            assertNotNull(value,key + " is missing from database.properties");
            assertFalse(value.isBlank(), key + " is empty in database.properties");
        }
    }
    @Test
    void getConnectionReturnsOpenConnection() throws SQLException{
        try (Connection conn = Database.getConnection()){
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }
    @Test
    void connectionCanRunSimpleQuery() throws SQLException {
        try (Connection conn = Database.getConnection();
             Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery("SELECT 1")) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }
    @Test
    void eachCallReturnsANewConnection () throws SQLException{
        try(Connection  first = Database.getConnection();
            Connection second = Database.getConnection()){
            assertNotSame(first, second);
        }


    }





}
