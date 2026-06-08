package com.ex2;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

public class DbConnectionTest {

    @Test
    public void testConnections() {
        List<String> passwords = List.of("", "root", "123456", "1234", "12345678", "admin", "mysql");
        String username = "root";
        String url = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";

        for (String password : passwords) {
            try {
                System.out.println("Trying password: '" + password + "'...");
                Connection conn = DriverManager.getConnection(url, username, password);
                if (conn != null) {
                    System.out.println("SUCCESS! Password is: '" + password + "'");
                    conn.close();
                    return;
                }
            } catch (Exception e) {
                System.out.println("Failed with password: '" + password + "': " + e.getMessage());
            }
        }
    }
}
