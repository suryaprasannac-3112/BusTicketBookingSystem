package service;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        try (Scanner sc = new Scanner(System.in)) {
            UserService userService = new UserService();
            RouteService routeService = new RouteService();
            BookingService bookingService = new BookingService();

            while (true) {
                System.out.println("\n===== BUS TICKET BOOKING SYSTEM =====");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.println("Enter your choice: ");

                int choice = sc.nextInt();
                sc.nextLine();

                if (choice == 1) {
                    System.out.print("Name: ");
                    String name = sc.nextLine();
                    System.out.print("Email: ");
                    String email = sc.nextLine();
                    System.out.print("Password: ");
                    String password = sc.nextLine();
                    System.out.print("Role (ADMIN/USER): ");
                    String role = sc.nextLine().toUpperCase();

                    String result = userService.register(name, email, password, role);
                    System.out.println(result);

                } else if (choice == 2) {
                    System.out.print("Email: ");
                    String email = sc.nextLine();
                    System.out.print("Password: ");
                    String password = sc.nextLine();

                    User user = userService.login(email, password);

                    try {
                        if (user != null) {
                            String role = user.getRole();
                            int userId = user.getUserId();
                            System.out.println("Login successful! Enter your choice");

                            if (role.equals("ADMIN")) {
                                boolean adminLoggedIn = true;
                                while (adminLoggedIn) {
                                    System.out.println("\n--- ADMIN MENU ---");
                                    System.out.println("1. Add Route");
                                    System.out.println("2. View All Routes");
                                    System.out.println("3. View All Bookings");
                                    System.out.println("4. Back to Main Menu");
                                    System.out.print("Choose: ");

                                    int adminChoice = sc.nextInt();
                                    sc.nextLine();

                                    if (adminChoice == 1) {
                                        System.out.print("Source: ");
                                        String source = sc.nextLine();
                                        System.out.print("Destination: ");
                                        String dest = sc.nextLine();
                                        System.out.print("Total Seats: ");
                                        int seats = sc.nextInt();
                                        System.out.print("Price: ");
                                        double price = sc.nextDouble();

                                        routeService.createRoute(source, dest, seats, price);
                                    } else if (adminChoice == 2) {
                                        routeService.viewRoutes();
                                    } else if (adminChoice == 3) {
                                        bookingService.viewBookings();
                                    } else if (adminChoice == 4) {
                                        adminLoggedIn = false;
                                        System.out.println("Logged out from Admin Menu.");
                                    } else {
                                        System.out.println("Invalid choice. Try again.");
                                    }
                                }

                            } else {
                                boolean userLoggedIn = true;
                                while (userLoggedIn) {
                                    System.out.println("\n--- USER MENU ---");
                                    System.out.println("1. View Routes");
                                    System.out.println("2. Seat Availability");
                                    System.out.println("3. Book Ticket");
                                    System.out.println("4. View My Bookings");
                                    System.out.println("5. Cancel Ticket");
                                    System.out.println("6. Logout");
                                    System.out.print("Choose: ");

                                    int userChoice = sc.nextInt();
                                    sc.nextLine();

                                    if (userChoice == 1) {
                                        routeService.viewRoutes();
                                    } else if (userChoice == 2) {
                                        System.out.print("Enter Route ID: ");
                                        int routeId = sc.nextInt();
                                        routeService.viewSeatAvailability(routeId);
                                    } else if (userChoice == 3) {
                                        System.out.print("Route ID: ");
                                        int routeId = sc.nextInt();
                                        System.out.print("Seat Number: ");
                                        int seatNumber = sc.nextInt();
                                        bookingService.bookSeat(userId, routeId, seatNumber);
                                    } else if (userChoice == 4) {
                                        bookingService.viewMyBookings(userId);
                                    } else if (userChoice == 5) {
                                        System.out.print("Enter Ticket ID to cancel: ");
                                        int ticketId = sc.nextInt();
                                        bookingService.cancelTicket(userId, ticketId);
                                    } else if (userChoice == 6) {
                                        userLoggedIn = false;
                                        System.out.println("Logged out from User Menu.");
                                    } else {
                                        System.out.println("Invalid choice. Try again.");
                                    }
                                }
                            }

                        } else {
                            System.out.println("Invalid credentials ❗");
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    System.exit(0);
                }
            }
        }
    }
}