-- JDBC Student Database Schema & Stored Procedures
CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

CREATE TABLE IF NOT EXISTS student (
    id INT PRIMARY KEY,
    name VARCHAR(50),
    mark INT,
    city VARCHAR(30)
);

-- ============================================================
-- C. Stored Procedures for CallableStatement Assignment
-- ============================================================
DELIMITER //

-- 1. Stored procedure to insert a student
DROP PROCEDURE IF EXISTS insert_student //
CREATE PROCEDURE insert_student(
    IN p_id INT,
    IN p_name VARCHAR(50),
    IN p_mark INT,
    IN p_city VARCHAR(30)
)
BEGIN
    INSERT INTO student (id, name, mark, city)
    VALUES (p_id, p_name, p_mark, p_city);
END //

-- 2. Stored procedure to update student marks
DROP PROCEDURE IF EXISTS update_student_mark //
CREATE PROCEDURE update_student_mark(
    IN p_id INT,
    IN p_mark INT
)
BEGIN
    UPDATE student
    SET mark = p_mark
    WHERE id = p_id;
END //

-- 3. Stored procedure to delete a student
DROP PROCEDURE IF EXISTS delete_student //
CREATE PROCEDURE delete_student(
    IN p_id INT
)
BEGIN
    DELETE FROM student
    WHERE id = p_id;
END //

-- 4. Stored procedure to display student details using IN parameter
DROP PROCEDURE IF EXISTS get_student_by_id //
CREATE PROCEDURE get_student_by_id(
    IN p_id INT
)
BEGIN
    SELECT id, name, mark, city
    FROM student
    WHERE id = p_id;
END //

-- 5. Stored procedure to return student marks using OUT parameter
DROP PROCEDURE IF EXISTS get_student_mark //
CREATE PROCEDURE get_student_mark(
    IN p_id INT,
    OUT p_mark INT
)
BEGIN
    SELECT mark INTO p_mark
    FROM student
    WHERE id = p_id;
END //

DELIMITER ;
