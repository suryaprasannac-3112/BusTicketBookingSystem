package service;

import java.sql.*;

public class BookingService {

    public void bookSeat(int userId, int routeId, int seatNumber) {

        String checkSeat = "SELECT is_booked FROM seats WHERE route_id=? AND seat_number=? FOR UPDATE";
        String getPrice = "SELECT price FROM routes WHERE route_id=?";
        String updateSeat = "UPDATE seats SET is_booked=true WHERE route_id=? AND seat_number=?";
        String insertTicket = "INSERT INTO tickets(user_id,route_id,seat_number,total_price) VALUES(?,?,?,?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement psCheck = con.prepareStatement(checkSeat)) {
                    psCheck.setInt(1, routeId);
                    psCheck.setInt(2, seatNumber);
                    try (ResultSet rsSeat = psCheck.executeQuery()) {
                        if (rsSeat.next() && !rsSeat.getBoolean("is_booked")) {

                            double price = 0;
                            try (PreparedStatement psPrice = con.prepareStatement(getPrice)) {
                                psPrice.setInt(1, routeId);
                                try (ResultSet rsPrice = psPrice.executeQuery()) {
                                    if (rsPrice.next()) {
                                        price = rsPrice.getDouble("price");
                                    }
                                }
                            }

                            try (PreparedStatement psUpdate = con.prepareStatement(updateSeat)) {
                                psUpdate.setInt(1, routeId);
                                psUpdate.setInt(2, seatNumber);
                                psUpdate.executeUpdate();
                            }

                            try (PreparedStatement psInsert = con.prepareStatement(insertTicket)) {
                                psInsert.setInt(1, userId);
                                psInsert.setInt(2, routeId);
                                psInsert.setInt(3, seatNumber);
                                psInsert.setDouble(4, price);
                                psInsert.executeUpdate();
                            }

                            con.commit();
                            System.out.println("Booking successful ✔️ Total Price: " + price);

                        } else {
                            System.out.println("Seat already booked ❗");
                            con.rollback();
                        }
                    }
                }
            } catch (SQLException ex) {
                con.rollback();
                throw ex; // Re-throw to be caught by the outer block
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewBookings() {
        String query = "SELECT t.ticket_id, u.name, r.source, r.destination, t.seat_number, t.total_price " +
                "FROM tickets t " +
                "JOIN users u ON t.user_id = u.user_id " +
                "JOIN routes r ON t.route_id = r.route_id";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- ALL BOOKINGS ---");
            while (rs.next()) {
                System.out.println("Ticket ID: " + rs.getInt("ticket_id") +
                        " | User: " + rs.getString("name") +
                        " | Route: " + rs.getString("source") + " to " + rs.getString("destination") +
                        " | Seat: " + rs.getInt("seat_number") +
                        " | Price: $" + rs.getDouble("total_price"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching bookings.");
        }
    }

    public void viewMyBookings(int userId) {
        String query = "SELECT t.ticket_id, r.source, r.destination, t.seat_number, t.total_price " +
                "FROM tickets t " +
                "JOIN routes r ON t.route_id = r.route_id " +
                "WHERE t.user_id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- MY BOOKINGS ---");
                boolean hasBookings = false;
                while (rs.next()) {
                    hasBookings = true;
                    System.out.println("Ticket ID: " + rs.getInt("ticket_id") +
                            " | Route: " + rs.getString("source") + " to " + rs.getString("destination") +
                            " | Seat: " + rs.getInt("seat_number") +
                            " | Price: $" + rs.getDouble("total_price"));
                }
                if (!hasBookings) {
                    System.out.println("No bookings found.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching your bookings.");
        }
    }

    public void cancelTicket(int userId, int ticketId) {
        String fetchTicket = "SELECT route_id, seat_number FROM tickets WHERE ticket_id = ? AND user_id = ?";
        String updateSeat = "UPDATE seats SET is_booked = false WHERE route_id = ? AND seat_number = ?";
        String deleteTicket = "DELETE FROM tickets WHERE ticket_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement psFetch = con.prepareStatement(fetchTicket)) {
                    psFetch.setInt(1, ticketId);
                    psFetch.setInt(2, userId);
                    try (ResultSet rsTicket = psFetch.executeQuery()) {
                        if (rsTicket.next()) {
                            int routeId = rsTicket.getInt("route_id");
                            int seatNumber = rsTicket.getInt("seat_number");

                            try (PreparedStatement psUpdate = con.prepareStatement(updateSeat)) {
                                psUpdate.setInt(1, routeId);
                                psUpdate.setInt(2, seatNumber);
                                psUpdate.executeUpdate();
                            }

                            try (PreparedStatement psDelete = con.prepareStatement(deleteTicket)) {
                                psDelete.setInt(1, ticketId);
                                psDelete.executeUpdate();
                            }

                            con.commit();
                            System.out.println("Ticket " + ticketId + " cancelled successfully! ✔️");
                        } else {
                            System.out.println("Ticket not found or doesn't belong to you ❗");
                            con.rollback();
                        }
                    }
                }
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException e) {
            System.out.println("Error cancelling ticket.");
            e.printStackTrace();
        }
    }
}