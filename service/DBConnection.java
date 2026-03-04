package service;

import java.sql.Connection;

public class DBConnection {

    public static Connection getConnection() {
        try {
            String url = "jdbc:mysql://localhost:3306/bus_booking_db";
            return java.sql.DriverManager.getConnection(url, "root", "$uryA@068");
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

}
