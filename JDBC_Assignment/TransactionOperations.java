package com.java.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;

public class TransactionOperations {

    private static final String DB_URL =
            System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/studentdb");
    private static final String DB_USER =
            System.getenv().getOrDefault("DB_USER", "root");
    private static final String DB_PASSWORD =
            System.getenv().getOrDefault("DB_PASSWORD", "root");

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static void addRow(PreparedStatement ps, int id, String name, int mark, String city)
            throws SQLException {
        ps.setInt(1, id);
        ps.setString(2, name);
        ps.setInt(3, mark);
        ps.setString(4, city);
        ps.executeUpdate();
    }

    public static void main(String[] args) {
        String insertSql = "INSERT INTO student (id, name, mark, city) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS student ("
                    + "id INT PRIMARY KEY, "
                    + "name VARCHAR(50), "
                    + "mark INT, "
                    + "city VARCHAR(30))");
            stmt.executeUpdate("DELETE FROM student WHERE id BETWEEN 301 AND 320");

            conn.setAutoCommit(false);

            // 1. Insert two student records using commit
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                addRow(ps, 301, "Ananya", 89, "Chennai");
                addRow(ps, 302, "Vikram", 77, "Hyderabad");
                conn.commit();
                System.out.println("1. Committed 2 student records (IDs 301, 302).");
            }

            // 2. Insert a record and rollback the transaction
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                addRow(ps, 303, "TempStudent", 55, "Salem");
                conn.rollback();
                System.out.println("2. Inserted ID 303 and rolled back transaction (not saved).");
            }

            // 3. Insert three records and rollback to a savepoint
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                addRow(ps, 304, "Kavya", 92, "Madurai");
                Savepoint sp = conn.setSavepoint("after_first_insert");

                addRow(ps, 305, "Suresh", 64, "Trichy");
                addRow(ps, 306, "Nisha", 71, "Erode");

                conn.rollback(sp); // Undoes IDs 305 and 306, keeps ID 304
                conn.commit();
                System.out.println("3. Inserted 3 records, rolled back to savepoint (kept ID 304, discarded 305 & 306).");
            }

            // 4. Insert five records using batch processing
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                Object[][] batchRows = {
                    {307, "Harish", 84, "Bengaluru"},
                    {308, "Lakshmi", 95, "Chennai"},
                    {309, "Deepak", 68, "Mumbai"},
                    {310, "Swathi", 90, "Coimbatore"},
                    {311, "Nikhil", 81, "Kochi"}
                };

                for (Object[] row : batchRows) {
                    ps.setInt(1, (int) row[0]);
                    ps.setString(2, (String) row[1]);
                    ps.setInt(3, (int) row[2]);
                    ps.setString(4, (String) row[3]);
                    ps.addBatch();
                }

                int[] results = ps.executeBatch();
                conn.commit();
                System.out.println("4. Batch processed " + results.length + " student records (IDs 307-311).");
            }

            // 5. Display the total number of students
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total_students FROM student")) {
                if (rs.next()) {
                    System.out.println("\n5. Total number of students in table: " + rs.getInt("total_students"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Transaction failed: " + e.getMessage());
        }
    }
}
// D. Simple Transaction Assignments:
// 1. Insert two student records using commit.
// 2. Insert a record and rollback the transaction.
// 3. Insert three records and rollback to a savepoint.
// 4. Insert five records using batch processing.
// 5. Display the total number of students.
