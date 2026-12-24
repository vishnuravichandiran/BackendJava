package com.java.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class StatementOperations {

    private static final String DB_URL =
            System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/studentdb");
    private static final String DB_USER =
            System.getenv().getOrDefault("DB_USER", "root");
    private static final String DB_PASSWORD =
            System.getenv().getOrDefault("DB_PASSWORD", "root");

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static void printResultSet(ResultSet rs) throws SQLException {
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.printf("ID: %-3d | Name: %-15s | Mark: %-3d | City: %s%n",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("mark"),
                    rs.getString("city"));
        }
        if (!found) {
            System.out.println("No student records found.");
        }
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Ensure table exists and reset sample rows for repeatable demonstration
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS student ("
                    + "id INT PRIMARY KEY, "
                    + "name VARCHAR(50), "
                    + "mark INT, "
                    + "city VARCHAR(30))");
            stmt.executeUpdate("DELETE FROM student WHERE id IN (1, 2, 3, 4)");
            stmt.executeUpdate(
                    "INSERT INTO student VALUES "
                    + "(1, 'Arun', 78, 'Chennai'), "
                    + "(2, 'Priya', 91, 'Bengaluru'), "
                    + "(3, 'Karthik', 74, 'Madurai')");

            // 1. Insert a new student record
            int inserted = stmt.executeUpdate(
                    "INSERT INTO student (id, name, mark, city) "
                    + "VALUES (4, 'Divya', 86, 'Coimbatore')");
            System.out.println("1. Inserted new student record (rows affected: " + inserted + ")");

            // 2. Display all student records
            System.out.println("\n2. All Student Records:");
            try (ResultSet rs = stmt.executeQuery("SELECT id, name, mark, city FROM student ORDER BY id")) {
                printResultSet(rs);
            }

            // 3. Update Arun's mark to 95
            int updated = stmt.executeUpdate(
                    "UPDATE student SET mark = 95 WHERE name = 'Arun'");
            System.out.println("\n3. Updated Arun's mark to 95 (rows affected: " + updated + ")");

            // 4. Delete student with ID 3
            int deleted = stmt.executeUpdate(
                    "DELETE FROM student WHERE id = 3");
            System.out.println("\n4. Deleted student with ID 3 (rows affected: " + deleted + ")");

            // 5. Display students who scored above 80
            System.out.println("\n5. Students who scored above 80:");
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT id, name, mark, city FROM student WHERE mark > 80 ORDER BY mark DESC")) {
                printResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
}
// A. Statement Assignment:
// 1. Insert a new student record.
// 2. Display all student records.
// 3. Update Arun's mark to 95.
// 4. Delete student with ID 3.
// 5. Display students who scored above 80.
