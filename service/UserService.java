package service;

import java.sql.*;

public class UserService {

    public String register(String name, String email, String password, String role) {
        // First check if user exists
        String checkQuery = "SELECT * FROM users WHERE email=?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement checkPs = con.prepareStatement(checkQuery)) {

            checkPs.setString(1, email);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    return "User already exists. Try to login.";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Registration failed ❗";
        }

        String query = "INSERT INTO users(name,email,password,role) VALUES(?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, role);

            ps.executeUpdate();
            return "Registration successful.";

        } catch (SQLException e) {
            System.out.println("Registration failed ❗");
            return "Registration failed ❗";
        }
    }

    public User login(String email, String password) {
        String query = "SELECT * FROM users WHERE email=? AND password=?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, email);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getString("role"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}