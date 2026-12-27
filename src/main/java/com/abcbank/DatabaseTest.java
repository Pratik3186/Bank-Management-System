package com.abcbank;

import com.abcbank.config.DatabaseConnection;
import java.sql.Connection;

public class DatabaseTest {

    public static void main(String[] args) {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            System.out.println("Connection is open: "
                    + !connection.isClosed());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}