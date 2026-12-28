package com.sms.dao;

import com.sms.model.Student;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for CRUD operations on the students table.
 * Uses PreparedStatement everywhere to prevent SQL injection.
 */
@Repository
public class StudentDAO {

    private final DBConnection db;

    // Constructor Injection by Spring IoC Container
    public StudentDAO(DBConnection db) {
        this.db = db;
    }

    // CREATE
    public void insert(Student s) throws SQLException {
        String sql = "INSERT INTO students "
                + "(full_name, age, gender, email, mobile_number, course, address, username, password) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getFullName());
            ps.setInt(2, s.getAge());
            ps.setString(3, s.getGender());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getMobileNumber());
            ps.setString(6, s.getCourse());
            ps.setString(7, s.getAddress());
            ps.setString(8, s.getUsername());
            ps.setString(9, s.getPassword());
            ps.executeUpdate();
        }
    }

    // READ ALL
    public List<Student> findAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT student_id, full_name, age, gender, email, mobile_number, course, address, username "
                + "FROM students ORDER BY student_id ASC";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs, false));
            }
        }
        return list;
    }

    // READ BY ID
    public Student findById(int studentId) throws SQLException {
        String sql = "SELECT student_id, full_name, age, gender, email, mobile_number, course, address, username "
                + "FROM students WHERE student_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs, false) : null;
            }
        }
    }

    // READ BY USERNAME (includes password hash for login authentication)
    public Student findByUsername(String username) throws SQLException {
        String sql = "SELECT student_id, full_name, age, gender, email, mobile_number, course, address, username, password "
                + "FROM students WHERE username = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs, true) : null;
            }
        }
    }

    // UPDATE (Admin - updates student details, optionally skipping password)
    public void updateByAdmin(Student s) throws SQLException {
        boolean changePassword = s.getPassword() != null && !s.getPassword().isEmpty();
        String sql = changePassword
                ? "UPDATE students SET full_name=?, age=?, gender=?, email=?, mobile_number=?, course=?, address=?, password=? WHERE student_id=?"
                : "UPDATE students SET full_name=?, age=?, gender=?, email=?, mobile_number=?, course=?, address=? WHERE student_id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getFullName());
            ps.setInt(2, s.getAge());
            ps.setString(3, s.getGender());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getMobileNumber());
            ps.setString(6, s.getCourse());
            ps.setString(7, s.getAddress());
            if (changePassword) {
                ps.setString(8, s.getPassword());
                ps.setInt(9, s.getStudentId());
            } else {
                ps.setInt(8, s.getStudentId());
            }
            ps.executeUpdate();
        }
    }

    // UPDATE (Student - ONLY permitted personal fields: mobile_number and address)
    // Returns affected row count (0 if the student account was deleted).
    public int updateProfileByStudent(int studentId, String mobileNumber, String address) throws SQLException {
        String sql = "UPDATE students SET mobile_number = ?, address = ? WHERE student_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mobileNumber);
            ps.setString(2, address);
            ps.setInt(3, studentId);
            return ps.executeUpdate();
        }
    }

    // DELETE
    public void deleteById(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.executeUpdate();
        }
    }

    // Duplicate checks for cleaner validation messages
    public boolean existsUsername(String username) throws SQLException {
        return exists("SELECT 1 FROM students WHERE username = ?", username);
    }

    public boolean existsEmailForOtherStudent(String email, int excludeStudentId) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE email = ? AND student_id <> ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, excludeStudentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean exists(String sql, String value) throws SQLException {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Student mapRow(ResultSet rs, boolean includePassword) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("student_id"));
        s.setFullName(rs.getString("full_name"));
        s.setAge(rs.getInt("age"));
        s.setGender(rs.getString("gender"));
        s.setEmail(rs.getString("email"));
        s.setMobileNumber(rs.getString("mobile_number"));
        s.setCourse(rs.getString("course"));
        s.setAddress(rs.getString("address"));
        s.setUsername(rs.getString("username"));
        if (includePassword) {
            s.setPassword(rs.getString("password"));
        }
        return s;
    }
}
