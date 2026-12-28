package com.sms.dao;

import com.sms.model.Admin;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * JDBC Data Access Object for the admins table.
 * DBConnection is injected by Spring IoC (constructor injection).
 */
@Repository
public class AdminDAO {

    private final DBConnection db;

    public AdminDAO(DBConnection db) {
        this.db = db;
    }

    public Admin findByUsername(String username) throws SQLException {
        String sql = "SELECT admin_id, username, password, full_name FROM admins WHERE username = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Admin admin = new Admin();
                    admin.setAdminId(rs.getInt("admin_id"));
                    admin.setUsername(rs.getString("username"));
                    admin.setPassword(rs.getString("password"));
                    admin.setFullName(rs.getString("full_name"));
                    return admin;
                }
            }
        }
        return null;
    }
}
