package com.learn.smartaskmanager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class NeonConnectionTest {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://ep-mute-shadow-ai0fwd4u.c-4.us-east-1.aws.neon.tech/neondb?sslmode=require";
        String user = "neondb_owner";
        String password = "npg_xAeXEB4Skt1j";

        System.out.println("Connecting to database...");

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            System.out.println("Connected to Neon PostgreSQL successfully!");
            
            try (Statement statement = connection.createStatement()) {
                ResultSet resultSet = statement.executeQuery("SELECT version()");
                if (resultSet.next()) {
                    System.out.println("Database Version: " + resultSet.getString(1));
                }
            }
        } catch (Exception e) {
            System.err.println("Connection failed!");
            e.printStackTrace();
        }
    }
}
