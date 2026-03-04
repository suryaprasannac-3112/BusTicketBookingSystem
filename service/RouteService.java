package service;

import java.sql.*;

public class RouteService {

    public void createRoute(String source, String destination, int totalSeats, double price) {
        String routeQuery = "INSERT INTO routes(source,destination,total_seats,price) VALUES(?,?,?,?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement psRoute = con.prepareStatement(routeQuery, Statement.RETURN_GENERATED_KEYS)) {
                    psRoute.setString(1, source);
                    psRoute.setString(2, destination);
                    psRoute.setInt(3, totalSeats);
                    psRoute.setDouble(4, price);
                    psRoute.executeUpdate();

                    int routeId = 0;
                    try (ResultSet rs = psRoute.getGeneratedKeys()) {
                        if (rs.next()) {
                            routeId = rs.getInt(1);
                        }
                    }

                    String seatQuery = "INSERT INTO seats(route_id,seat_number) VALUES(?,?)";
                    try (PreparedStatement psSeat = con.prepareStatement(seatQuery)) {
                        for (int i = 1; i <= totalSeats; i++) {
                            psSeat.setInt(1, routeId);
                            psSeat.setInt(2, i);
                            psSeat.addBatch();
                        }
                        psSeat.executeBatch();
                    }
                    con.commit();
                    System.out.println("Route created successfully ✔️");
                }
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewRoutes() {
        String query = "SELECT * FROM routes";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- AVAILABLE ROUTES ---");
            while (rs.next()) {
                System.out.println("Route ID: " + rs.getInt("route_id") +
                        " | Source: " + rs.getString("source") +
                        " | Destination: " + rs.getString("destination") +
                        " | Price: $" + rs.getDouble("price") +
                        " | Total Seats: " + rs.getInt("total_seats"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching routes.");
        }
    }

    public void viewSeatAvailability(int routeId) {
        String query = "SELECT seat_number, is_booked FROM seats WHERE route_id = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, routeId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- SEAT AVAILABILITY (Route " + routeId + ") ---");
                int available = 0;
                while (rs.next()) {
                    int seatNum = rs.getInt("seat_number");
                    boolean isBooked = rs.getBoolean("is_booked");
                    System.out.print("[Seat " + seatNum + ": " + (isBooked ? "BOOKED" : "AVAILABLE") + "] ");
                    if (!isBooked)
                        available++;
                    if (seatNum % 4 == 0)
                        System.out.println(); // newline every 4 seats
                }
                System.out.println("\nTotal Available Seats: " + available);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching seat availability.");
        }
    }
}