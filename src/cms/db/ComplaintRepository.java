package cms.db;

import cms.model.Complaint;
import cms.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ComplaintRepository {
	private static final String SELECT_ALL ="SELECT c.*, u.name AS student_name FROM complaints c " + "LEFT JOIN users u ON u.email = c.student_email ";
    public void save(Complaint c) throws Exception {
        String sql = "INSERT INTO complaints " + "(description, category, status, student_email, staff_email, date) " + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, c.getDescription());
            stmt.setString(2, c.getCategory());
            stmt.setString(3, c.getStatus());
            stmt.setString(4, c.getStudentEmail());
            stmt.setString(5, c.getStaffEmail());
            stmt.setString(6, c.getDate());
            stmt.executeUpdate();
        }
    }
    public List<Complaint> getComplaints(User user) throws Exception {
        List<Complaint> list = new ArrayList<>();
        String sql;
        if (user.getRole().equals("STAFF")) {
            sql = SELECT_ALL + "WHERE c.staff_email = ?";
        } else {
            sql = SELECT_ALL;
        }
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
             if (user.getRole().equals("STAFF")) {
                stmt.setString(1, user.getEmail());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(readComplaint(rs));
                }
            }
        }

        return list;
    }

    public Complaint findById(int id) throws Exception {
        Complaint c = null;
        String sql = SELECT_ALL + "WHERE c.id = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    c = readComplaint(rs);
                }
            }
        }
        return c;
    }
    public List<Complaint> findById(String studentEmail) throws Exception {
        List<Complaint> list = new ArrayList<>();
        String sql = SELECT_ALL + "WHERE c.student_email = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, studentEmail);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(readComplaint(rs));
                }
            }
        }
        return list;
    }
    public void assignStaff(int id, String email) throws Exception {
        String sql = "UPDATE complaints " + "SET staff_email = ?, status = 'PENDING' WHERE id = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setInt(2, id);
            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new Exception("Complaint not found.");
            }
        }
    }
    public void updateStatus(int id, String status) throws Exception {
        if (!status.equals("ONGOING") && !status.equals("RESOLVED")) {
            throw new Exception("Invalid complaint status.");
        }
        String sql = "UPDATE complaints SET status = ? WHERE id = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, id);
            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new Exception("Complaint not found.");
            }
        }
    }
    private Complaint readComplaint(ResultSet rs) throws Exception {
        Complaint c = new Complaint(
                rs.getInt("id"),
                rs.getString("description"),
                rs.getString("category"),
                rs.getString("status"),
                rs.getString("student_email"),
                rs.getString("staff_email"),
                rs.getString("date")
        );
        c.setStudentName(rs.getString("student_name"));
        return c;
    }
}
