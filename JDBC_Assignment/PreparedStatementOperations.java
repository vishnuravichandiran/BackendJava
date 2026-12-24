package com.java.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class PreparedStatementOperations {

    private static final String DB_URL =
            System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/studentdb");
    private static final String DB_USER =
            System.getenv().getOrDefault("DB_USER", "root");
    private static final String DB_PASSWORD =
            System.getenv().getOrDefault("DB_PASSWORD", "root");

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static int readInt(Scanner sc, String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(sc.nextLine().trim());
    }

    private static String readText(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static void insertStudent(Connection conn, Scanner sc) throws SQLException {
        System.out.println("--- 1. Insert Student Record ---");
        int id = readInt(sc, "Enter Student ID: ");
        String name = readText(sc, "Enter Student Name: ");
        int mark = readInt(sc, "Enter Student Mark: ");
        String city = readText(sc, "Enter Student City: ");

        String sql = "INSERT INTO student (id, name, mark, city) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, mark);
            ps.setString(4, city);
            int rows = ps.executeUpdate();
            System.out.println("Record inserted successfully (rows affected: " + rows + ").");
        }
    }

    private static void updateStudentMark(Connection conn, Scanner sc) throws SQLException {
        System.out.println("\n--- 2. Update Student Mark ---");
        int id = readInt(sc, "Enter Student ID to update: ");
        int newMark = readInt(sc, "Enter New Mark: ");

        String sql = "UPDATE student SET mark = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newMark);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Mark updated successfully for ID " + id + ".");
            } else {
                System.out.println("No student found with ID " + id + ".");
            }
        }
    }

    private static void displayStudentById(Connection conn, Scanner sc) throws SQLException {
        System.out.println("\n--- 3. Display Student Details by ID ---");
        int id = readInt(sc, "Enter Student ID to search: ");

        String sql = "SELECT id, name, mark, city FROM student WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.printf("ID: %d | Name: %s | Mark: %d | City: %s%n",
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("mark"),
                            rs.getString("city"));
                } else {
                    System.out.println("No student found with ID " + id + ".");
                }
            }
        }
    }

    private static void displayStudentsByCity(Connection conn, Scanner sc) throws SQLException {
        System.out.println("\n--- 4. Display Students by City ---");
        String city = readText(sc, "Enter City Name: ");

        String sql = "SELECT id, name, mark, city FROM student WHERE city = ? ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, city);
            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("ID: %d | Name: %s | Mark: %d | City: %s%n",
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("mark"),
                            rs.getString("city"));
                }
                if (!found) {
                    System.out.println("No students found from city: " + city);
                }
            }
        }
    }

    private static void deleteStudentById(Connection conn, Scanner sc) throws SQLException {
        System.out.println("\n--- 5. Delete Student Record by ID ---");
        int id = readInt(sc, "Enter Student ID to delete: ");

        String sql = "DELETE FROM student WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Student with ID " + id + " deleted successfully.");
            } else {
                System.out.println("No student found with ID " + id + ".");
            }
        }
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             Scanner sc = new Scanner(System.in)) {

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS student ("
                    + "id INT PRIMARY KEY, "
                    + "name VARCHAR(50), "
                    + "mark INT, "
                    + "city VARCHAR(30))");

            insertStudent(conn, sc);
            updateStudentMark(conn, sc);
            displayStudentById(conn, sc);
            displayStudentsByCity(conn, sc);
            deleteStudentById(conn, sc);

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
}
// B. PreparedStatement Assignment:
// 1. Accept student ID, name, mark and city using Scanner and insert the record.
// 2. Accept student ID and update the mark.
// 3. Accept student ID and display student details.
// 4. Accept city and display students from that city.
// 5. Accept student ID and delete the record.
