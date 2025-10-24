package main;

import config.config;
import java.sql.*;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        config db = new config();
        db.connectDB();

        createDefaultAdmin();
        mainMenu();
    }

    // ===================== MAIN MENU =====================
    public static void mainMenu() {
        while (true) {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    loginMenu();
                    break;
                case 2:
                    registerMenu();
                    break;
                case 3:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // ===================== CREATE DEFAULT ADMIN =====================
    public static void createDefaultAdmin() {
        try (Connection conn = config.connectDB();
             PreparedStatement check = conn.prepareStatement("SELECT * FROM tble_user WHERE Type = 'Admin'");
             ResultSet rs = check.executeQuery()) {

            if (!rs.next()) {
                String sql = "INSERT INTO tble_user (Name, Email, Pass, Type, Status) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement insert = conn.prepareStatement(sql);
                insert.setString(1, "KING");
                insert.setString(2, "king@gmail.com");
                insert.setString(3, "admin123");
                insert.setString(4, "Admin");
                insert.setString(5, "Approved");
                insert.executeUpdate();
                System.out.println("✅ Default admin created: king@gmail.com / admin123");
            }
        } catch (SQLException e) {
            System.out.println("Error creating admin: " + e.getMessage());
        }
    }

    // ===================== LOGIN MENU =====================
    public static void loginMenu() {
        System.out.print("\nEnter Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Password: ");
        String pass = sc.nextLine();

        try (Connection conn = config.connectDB();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM tble_user WHERE Email = ? AND Pass = ?")) {

            ps.setString(1, email);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.out.println("❌ Invalid credentials!");
                return;
            }

            String type = rs.getString("Type");
            String status = rs.getString("Status");
            int userId = rs.getInt("user_ID");
            String name = rs.getString("Name");

            switch (type.toLowerCase()) {
                case "admin":
                    System.out.println("Welcome Admin " + name + "!");
                    adminMenu();
                    break;
                case "driver":
                    if (!status.equalsIgnoreCase("Approved")) {
                        System.out.println("⏳ Your driver account is still pending admin approval.");
                    } else {
                        driverMenu(userId, name);
                    }
                    break;
                case "passenger":
                    System.out.println("Welcome Passenger " + name + "!");
                    passengerMenu(userId, name);
                    break;
                default:
                    System.out.println("Unknown user type.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ===================== REGISTER MENU =====================
    public static void registerMenu() {
        System.out.println("\n--- REGISTER ---");
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Password: ");
        String pass = sc.nextLine();

        String type = "";
        while (true) {
            System.out.print("Enter Type [Passenger/Driver]: ");
            type = sc.nextLine().trim();
            if (type.equalsIgnoreCase("Passenger") || type.equalsIgnoreCase("Driver"))
                break;
            System.out.println("Invalid input.");
        }

        String status = type.equalsIgnoreCase("Driver") ? "Pending" : "Approved";

        try (Connection conn = config.connectDB()) {
            if (type.equalsIgnoreCase("Driver")) {
                if (!checkDriverRequirements()) {
                    System.out.println("❌ Requirements not met.");
                    return;
                }

                System.out.print("Enter Vehicle Plate Number: ");
                String plate = sc.nextLine();
                System.out.print("Enter Vehicle Model: ");
                String model = sc.nextLine();

                String sql = "INSERT INTO tble_user (Name, Email, Pass, Type, Status, PlateNo, VehicleModel) VALUES (?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, pass);
                ps.setString(4, type);
                ps.setString(5, status);
                ps.setString(6, plate);
                ps.setString(7, model);
                ps.executeUpdate();
            } else {
                String sql = "INSERT INTO tble_user (Name, Email, Pass, Type, Status) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, pass);
                ps.setString(4, type);
                ps.setString(5, status);
                ps.executeUpdate();
            }

            System.out.println(type.equalsIgnoreCase("Driver")
                    ? "🚗 Driver registered! Waiting for admin approval."
                    : "✅ Passenger registered successfully!");

        } catch (SQLException e) {
            System.out.println("Error registering: " + e.getMessage());
        }
    }

    // ===================== DRIVER REQUIREMENTS =====================
    public static boolean checkDriverRequirements() {
        System.out.println("\n--- DRIVER REQUIREMENTS ---");
        System.out.print("Do you have a valid license? (Y/N): ");
        char license = sc.next().charAt(0);
        sc.nextLine();
        System.out.print("Do you have a registered vehicle? (Y/N): ");
        char vehicle = sc.next().charAt(0);
        sc.nextLine();
        System.out.print("Do you have 1+ year experience? (Y/N): ");
        char exp = sc.next().charAt(0);
        sc.nextLine();

        return (license == 'Y' || license == 'y') && (vehicle == 'Y' || vehicle == 'y') && (exp == 'Y' || exp == 'y');
    }

    // ===================== ADMIN MENU =====================
    public static void adminMenu() {
        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. View All Users");
            System.out.println("2. Approve Pending Drivers");
            System.out.println("3. Ban Driver");
            System.out.println("4. Logout");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    viewUsers();
                    break;
                case 2:
                    approvePendingDrivers();
                    break;
                case 3:
                    banDriver();
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // ===================== VIEW USERS =====================
    public static void viewUsers() {
        String sql = "SELECT user_ID, Name, Email, Type, Status FROM tble_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] cols = {"user_ID", "Name", "Email", "Type", "Status"};
        new config().viewRecords(sql, headers, cols);
    }

    // ===================== APPROVE DRIVERS =====================
    public static void approvePendingDrivers() {
        System.out.println("\n--- PENDING DRIVERS ---");
        try (Connection conn = config.connectDB();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM tble_user WHERE Type='Driver' AND Status='Pending'");
             ResultSet rs = ps.executeQuery()) {

            boolean hasPending = false;
            while (rs.next()) {
                hasPending = true;
                System.out.println("ID: " + rs.getInt("user_ID") + " | " + rs.getString("Name"));
            }
            if (!hasPending) {
                System.out.println("No pending drivers.");
                return;
            }

            System.out.print("Enter ID to approve: ");
            int id = sc.nextInt();
            sc.nextLine();

            PreparedStatement update = conn.prepareStatement("UPDATE tble_user SET Status='Approved' WHERE user_ID=?");
            update.setInt(1, id);
            update.executeUpdate();
            System.out.println("✅ Driver approved!");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ===================== BAN DRIVER =====================
    public static void banDriver() {
        System.out.println("\n--- APPROVED DRIVERS ---");
        try (Connection conn = config.connectDB();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM tble_user WHERE Type='Driver' AND Status='Approved'");
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("ID: " + rs.getInt("user_ID") + " | " + rs.getString("Name"));
            }
            if (!found) {
                System.out.println("No approved drivers.");
                return;
            }

            System.out.print("Enter driver ID to ban: ");
            int id = sc.nextInt();
            sc.nextLine();

            PreparedStatement update = conn.prepareStatement("UPDATE tble_user SET Status='Banned' WHERE user_ID=?");
            update.setInt(1, id);
            update.executeUpdate();
            System.out.println("🚫 Driver banned!");
        } catch (SQLException e) {
            System.out.println("Error banning driver: " + e.getMessage());
        }
    }

    // ===================== PASSENGER MENU =====================
    public static void passengerMenu(int userId, String name) {
        while (true) {
            System.out.println("\n===== PASSENGER MENU =====");
            System.out.println("1. Book Ride");
            System.out.println("2. Logout");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    bookRide(userId);
                    break;
                case 2:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // ===================== DRIVER MENU =====================
    public static void driverMenu(int userId, String name) {
        System.out.println("\nWelcome Driver " + name + "! Waiting for ride requests...");
    }

    // ===================== BOOK RIDE =====================
    public static void bookRide(int passengerId) {
        try (Connection conn = config.connectDB();
             PreparedStatement driverStmt = conn.prepareStatement(
                     "SELECT * FROM tble_user WHERE Type='Driver' AND Status='Approved' ORDER BY RANDOM() LIMIT 1")) {

            ResultSet rs = driverStmt.executeQuery();
            if (!rs.next()) {
                System.out.println("No available drivers at the moment.");
                return;
            }

            int driverId = rs.getInt("user_ID");
            String driverName = rs.getString("Name");
            String plate = rs.getString("PlateNo");
            String model = rs.getString("VehicleModel");

            System.out.print("Enter Pickup Location: ");
            String pickup = sc.nextLine();
            System.out.print("Enter Dropoff Location: ");
            String dropoff = sc.nextLine();

            String sql = "INSERT INTO tble_ride (passenger_id, driver_id, pickup_location, dropoff_location, status) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, passengerId);
            ps.setInt(2, driverId);
            ps.setString(3, pickup);
            ps.setString(4, dropoff);
            ps.setString(5, "Ongoing");
            ps.executeUpdate();

            System.out.println("\n🚗 Ride booked successfully!");
            System.out.println("Driver: " + driverName);
            System.out.println("Vehicle: " + model + " (" + plate + ")");
            System.out.println("Pickup: " + pickup);
            System.out.println("Dropoff: " + dropoff);

        } catch (SQLException e) {
            System.out.println("Error booking ride: " + e.getMessage());
        }
    }
}
