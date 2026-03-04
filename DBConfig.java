
import java.sql.*;

public class DBConfig {
    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/bus_booking_db";
        return DriverManager.getConnection(url, "root", "$uryA@068"); // Update password
    }
}