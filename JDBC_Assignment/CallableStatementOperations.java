package com.java.jdbc;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

public class CallableStatementOperations {

    private static final String DB_URL =
            System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/studentdb");
    private static final String DB_USER =
            System.getenv().getOrDefault("DB_USER", "root");
    private static final String DB_PASSWORD =
            System.getenv().getOrDefault("DB_PASSWORD", "root");

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static void setupSchemaAndProcedures(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS student ("
                    + "id INT PRIMARY KEY, "
                    + "name VARCHAR(50), "
                    + "mark INT, "
                    + "city VARCHAR(30))");

            // 1. Stored procedure to insert a student
            stmt.execute("DROP PROCEDURE IF EXISTS insert_student");
            stmt.execute(
                    "CREATE PROCEDURE insert_student("
                    + "IN p_id INT, IN p_name VARCHAR(50), IN p_mark INT, IN p_city VARCHAR(30)) "
                    + "BEGIN "
                    + "INSERT INTO student (id, name, mark, city) VALUES (p_id, p_name, p_mark, p_city); "
                    + "END");

            // 2. Stored procedure to update student marks
            stmt.execute("DROP PROCEDURE IF EXISTS update_student_mark");
            stmt.execute(
                    "CREATE PROCEDURE update_student_mark(IN p_id INT, IN p_mark INT) "
                    + "BEGIN "
                    + "UPDATE student SET mark = p_mark WHERE id = p_id; "
                    + "END");

            // 3. Stored procedure to delete a student
            stmt.execute("DROP PROCEDURE IF EXISTS delete_student");
            stmt.execute(
                    "CREATE PROCEDURE delete_student(IN p_id INT) "
                    + "BEGIN "
                    + "DELETE FROM student WHERE id = p_id; "
                    + "END");

            // 4. Stored procedure to display student details using IN parameter
            stmt.execute("DROP PROCEDURE IF EXISTS get_student_by_id");
            stmt.execute(
                    "CREATE PROCEDURE get_student_by_id(IN p_id INT) "
                    + "BEGIN "
                    + "SELECT id, name, mark, city FROM student WHERE id = p_id; "
                    + "END");

            // 5. Stored procedure to return student marks using OUT parameter
            stmt.execute("DROP PROCEDURE IF EXISTS get_student_mark");
            stmt.execute(
                    "CREATE PROCEDURE get_student_mark(IN p_id INT, OUT p_mark INT) "
                    + "BEGIN "
                    + "SELECT mark INTO p_mark FROM student WHERE id = p_id; "
                    + "END");
        }
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            setupSchemaAndProcedures(conn);

            try (Statement cleanup = conn.createStatement()) {
                cleanup.executeUpdate("DELETE FROM student WHERE id IN (201, 202)");
            }

            // 1. Call stored procedure to insert students
            try (CallableStatement cs = conn.prepareCall("{call insert_student(?, ?, ?, ?)}")) {
                cs.setInt(1, 201);
                cs.setString(2, "Meera");
                cs.setInt(3, 84);
                cs.setString(4, "Chennai");
                cs.execute();

                cs.setInt(1, 202);
                cs.setString(2, "Rohan");
                cs.setInt(3, 76);
                cs.setString(4, "Pune");
                cs.execute();
                System.out.println("1. Inserted students 201 (Meera) and 202 (Rohan) via insert_student.");
            }

            // 2. Call stored procedure to update student marks
            try (CallableStatement cs = conn.prepareCall("{call update_student_mark(?, ?)}")) {
                cs.setInt(1, 201);
                cs.setInt(2, 93);
                cs.execute();
                System.out.println("2. Updated mark for ID 201 to 93 via update_student_mark.");
            }

            // 3. Call stored procedure to display student details using IN parameter
            System.out.println("\n3. Student details for ID 201 (IN parameter):");
            try (CallableStatement cs = conn.prepareCall("{call get_student_by_id(?)}")) {
                cs.setInt(1, 201);
                try (ResultSet rs = cs.executeQuery()) {
                    if (rs.next()) {
                        System.out.printf("ID: %d | Name: %s | Mark: %d | City: %s%n",
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getInt("mark"),
                                rs.getString("city"));
                    }
                }
            }

            // 4. Call stored procedure to return student marks using OUT parameter
            try (CallableStatement cs = conn.prepareCall("{call get_student_mark(?, ?)}")) {
                cs.setInt(1, 201);
                cs.registerOutParameter(2, Types.INTEGER);
                cs.execute();
                int mark = cs.getInt(2);
                System.out.println("\n4. Returned mark for ID 201 (OUT parameter): " + mark);
            }

            // 5. Call stored procedure to delete a student
            try (CallableStatement cs = conn.prepareCall("{call delete_student(?)}")) {
                cs.setInt(1, 202);
                cs.execute();
                System.out.println("\n5. Deleted student with ID 202 via delete_student.");
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
}
// C. CallableStatement Assignment:
// 1. Create a stored procedure to insert a student.
// 2. Create a stored procedure to update student marks.
// 3. Create a stored procedure to delete a student.
// 4. Create a stored procedure to display student details using IN parameter.
// 5. Create a stored procedure to return student marks using OUT parameter.
