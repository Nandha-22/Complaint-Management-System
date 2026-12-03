package cms.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class FeedbackRepository {

    public void saveFeedback(int complaintId, String studentEmail,
                             int rating, String comment) throws Exception {

        if (rating != 0 && rating != 50 && rating != 100) {
            throw new Exception("Invalid feedback rating.");
        }

        try (Connection con = DatabaseConnection.getInstance().getConnection()) {
            String ownerSql = "SELECT student_email FROM complaints WHERE id = ?";
            try (PreparedStatement stmt = con.prepareStatement(ownerSql)) {
                stmt.setInt(1, complaintId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new Exception("Complaint not found.");
                    }
                    if (studentEmail.equalsIgnoreCase(rs.getString("student_email"))) {
                    	throw new Exception("You cannot rate your own complaint.");
                    }
                }
            }

            String checkSql = "SELECT id FROM complaint_feedback " + "WHERE complaint_id = ? AND student_email = ?";

            try (PreparedStatement stmt = con.prepareStatement(checkSql)) {
                stmt.setInt(1, complaintId);
                stmt.setString(2, studentEmail);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        throw new Exception("You have already given feedback.");
                    }
                }
            }

            String insertSql = "INSERT INTO complaint_feedback " + "(complaint_id, student_email, rating, comment) " + "VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = con.prepareStatement(insertSql)) {
                stmt.setInt(1, complaintId);
                stmt.setString(2, studentEmail);
                stmt.setInt(3, rating);
                stmt.setString(4, comment == null ? "" : comment.trim());
                stmt.executeUpdate();
            }
        }
    }

    public double getCredibilityScore(int complaintId) throws Exception {
        String sql = "SELECT AVG(rating) AS score " + "FROM complaint_feedback WHERE complaint_id = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, complaintId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    double score = rs.getDouble("score");
                    if (rs.wasNull()) {
                        return -1;
                    }
                    return score;
                }
            }
        }
        return -1;
    }

    public int getFeedbackCount(int complaintId) throws Exception {
        String sql = "SELECT COUNT(*) FROM complaint_feedback " + "WHERE complaint_id = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, complaintId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
}
