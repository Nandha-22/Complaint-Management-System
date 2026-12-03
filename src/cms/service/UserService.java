package cms.service;

import cms.db.DatabaseConnection;
import cms.model.User;
import cms.model.Student;
import cms.model.Admin;
import cms.model.Staff;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UserService {
	public User login(String email, String password) throws Exception {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String userEmail = rs.getString("email");
                    String role = rs.getString("role");
                    if (role.equals("STUDENT")) {
                        return new Student(id, name, userEmail);
                    } else if (role.equals("ADMIN")) {
                        return new Admin(id, name, userEmail);
                    } else if (role.equals("STAFF")) {
                        return new Staff(id, name, userEmail);
                    }
                }
            }
        }
        return null;
    }
    public boolean registerStudent(String name, String email, String password) throws Exception {
        return registerUser(name, email, password, "STUDENT");
    }
    public boolean registerUser(String name, String email, String password, String role) throws Exception {
        String checkSql = "SELECT email FROM users WHERE email = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection(); PreparedStatement check = con.prepareStatement(checkSql)) {
            check.setString(1, email);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return false;
                }
            }
            String insertSql = "INSERT INTO users (name, email, password, role) " + "VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = con.prepareStatement(insertSql)) {
                stmt.setString(1, name);
                stmt.setString(2, email);
                stmt.setString(3, password);
                stmt.setString(4, role);
                stmt.executeUpdate();
            }
        }

        return true;
    }
    public List<String> getStaffEmails() throws Exception {
        List<String> list = new ArrayList<>();
        String sql = "SELECT email FROM users WHERE role = 'STAFF'";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("email"));
            }
        }
        return list;
    }
}
