package Practice;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.Scanner;

public class Hospital {

    static Scanner sc = new Scanner(System.in);

    // JDBC Connection
    static Connection getConnection() throws SQLException {

        String url = "jdbc:mysql://localhost:3306/hospital_db";
        String username = "root";
        String password = "1234";

        return DriverManager.getConnection(url, username, password);
    }

    // 1. Patient Registration
    static void registerPatient() {

        String query = "INSERT INTO patient11 " +
                "(patient_name, age, gender, phone, address, " +
                "patient_status, admission_date) " +
                "VALUES (?, ?, ?, ?, ?, 'ALIVE', ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            System.out.println("\n--- PATIENT REGISTRATION ---");

            System.out.print("Enter Patient Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Age: ");
            int age = Integer.parseInt(sc.nextLine());

            System.out.print("Enter Gender: ");
            String gender = sc.nextLine();

            System.out.print("Enter Phone: ");
            String phone = sc.nextLine();

            System.out.print("Enter Address: ");
            String address = sc.nextLine();

            System.out.print("Enter Admission Date (YYYY-MM-DD): ");
            Date admissionDate = Date.valueOf(sc.nextLine());

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, phone);
            ps.setString(5, address);
            ps.setDate(6, admissionDate);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("\nPatient Registered Successfully!");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // 2. Display All Patients+
    static void showAllPatients() {

        String query = "SELECT * FROM patient";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- ALL REGISTERED PATIENTS ---");

            while (rs.next()) {

                System.out.println("\nPatient ID: " + rs.getInt("patient_id"));
                System.out.println("Name: " + rs.getString("patient_name"));
                System.out.println("Age: " + rs.getInt("age"));
                System.out.println("Gender: " + rs.getString("gender"));
                System.out.println("Phone: " + rs.getString("phone"));
                System.out.println("Address: " + rs.getString("address"));
                System.out.println("Admission Date: " + rs.getDate("admission_date"));
                System.out.println("Death Date: " + rs.getDate("death_date"));
                System.out.println("Status: " + rs.getString("patient_status"));

                System.out.println("-----------------------------");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // 3. Display Alive Patients
    static void showAlivePatients() {

        String query = "SELECT * FROM patient11 WHERE patient_status = 'ALIVE'";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- ALIVE PATIENTS ---");

            while (rs.next()) {

                System.out.println("\nPatient ID: " + rs.getInt("patient_id"));
                System.out.println("Name: " + rs.getString("patient_name"));
                System.out.println("Age: " + rs.getInt("age"));
                System.out.println("Gender: " + rs.getString("gender"));
                System.out.println("Admission Date: " + rs.getDate("admission_date"));
                System.out.println("Status: " + rs.getString("patient_status"));
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // 4. Display Deceased Patients
    static void showDeceasedPatients() {

        String query = "SELECT * FROM patient11 WHERE patient_status = 'DECEASED'";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- DECEASED PATIENTS ---");

            while (rs.next()) {

                System.out.println("\nPatient ID: " + rs.getInt("patient_id"));
                System.out.println("Name: " + rs.getString("patient_name"));
                System.out.println("Age: " + rs.getInt("age"));
                System.out.println("Gender: " + rs.getString("gender"));
                System.out.println("Admission Date: " + rs.getDate("admission_date"));
                System.out.println("Death Date: " + rs.getDate("death_date"));
                System.out.println("Status: " + rs.getString("patient_status"));
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // 5. Update Patient Death Details
    static void markDeceased() {

        try (Connection con = getConnection()) {

            System.out.println("\n--- UPDATE PATIENT DEATH DETAILS ---");

            System.out.print("Enter Patient ID: ");
            int id = Integer.parseInt(sc.nextLine());

            // Check patient details first
            String checkQuery = "SELECT * FROM patient11 WHERE patient_id = ?";

            try (PreparedStatement check = con.prepareStatement(checkQuery)) {

                check.setInt(1, id);

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next()) {

                        System.out.println("Patient Name: " +
                                rs.getString("patient_name"));

                        System.out.println("Current Status: " +
                                rs.getString("patient_status"));

                        if ("DECEASED".equalsIgnoreCase(
                                rs.getString("patient_status"))) {

                            System.out.println("Patient is already marked deceased.");
                            return;
                        }

                    } else {

                        System.out.println("Patient ID not found!");
                        return;
                    }
                }
            }

            System.out.print("Enter Death Date (YYYY-MM-DD): ");
            Date deathDate = Date.valueOf(sc.nextLine());

            String updateQuery = "UPDATE patient SET " +
                    "patient_status = 'DECEASED', death_date = ? " +
                    "WHERE patient_id = ? AND patient_status = 'ALIVE'";

            try (PreparedStatement ps = con.prepareStatement(updateQuery)) {

                ps.setDate(1, deathDate);
                ps.setInt(2, id);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Patient Death Details Updated Successfully!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Main Menu
    public static void main(String[] args) {

        int choice = 0;

        do {

            System.out.println("\n====================================");
            System.out.println("       HOSPITAL MANAGEMENT SYSTEM");
            System.out.println("====================================");

            System.out.println("1. Register Patient");
            System.out.println("2. Show All Patients");
            System.out.println("3. Show Alive Patients");
            System.out.println("4. Show Deceased Patients");
            System.out.println("5. Update Death Details");
            System.out.println("6. Exit");

            System.out.print("\nEnter Your Choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1:
                        registerPatient();
                        break;

                    case 2:
                        showAllPatients();
                        break;

                    case 3:
                        showAlivePatients();
                        break;

                    case 4:
                        showDeceasedPatients();
                        break;

                    case 5:
                        markDeceased();
                        break;

                    case 6:
                        System.out.println("Thank You!");
                        break;

                    default:
                        System.out.println("Invalid Choice!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }

        } while (choice != 6);

        sc.close();
    }
}