package cms.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
	private static DatabaseConnection instance;
    private static final String URL = "jdbc:sqlite:complaints.db";
    private DatabaseConnection() {
        createTables();
    }
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
    private void createTables() {
        String usersTable = "CREATE TABLE IF NOT EXISTS users (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, " + "name TEXT NOT NULL, " + "email TEXT NOT NULL UNIQUE COLLATE NOCASE, " + "password TEXT NOT NULL, " + "role TEXT NOT NULL CHECK " + "(role IN ('STUDENT', 'ADMIN', 'STAFF'))" + ")";
        String complaintsTable = "CREATE TABLE IF NOT EXISTS complaints (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, " + "description TEXT NOT NULL, " + "category TEXT NOT NULL, " + "status TEXT NOT NULL DEFAULT 'PENDING' " + "CHECK (status IN ('PENDING', 'ONGOING', 'RESOLVED')), " + "student_email TEXT NOT NULL, " + "staff_email TEXT, " + "date TEXT NOT NULL" + ")";
        String feedbackTable = "CREATE TABLE IF NOT EXISTS complaint_feedback (" +"id INTEGER PRIMARY KEY AUTOINCREMENT, " +"complaint_id INTEGER NOT NULL, " +"student_email TEXT NOT NULL, " +"rating INTEGER NOT NULL CHECK (rating IN (0, 50, 100)), " + "comment TEXT, " +"UNIQUE (complaint_id, student_email), " + "FOREIGN KEY (complaint_id) REFERENCES complaints(id))";
        try (Connection con = getConnection();
             Statement stmt = con.createStatement()) {
            stmt.executeUpdate(usersTable);
            stmt.executeUpdate(complaintsTable);
            stmt.executeUpdate(feedbackTable);
            stmt.executeUpdate("INSERT OR IGNORE INTO users (name, email, password, role) " + "VALUES ('Admin', 'admin@cms.com', 'admin123', 'ADMIN')");
            System.out.println("Database and tables created successfully.");
        } catch (SQLException e) {
            throw new RuntimeException("Database initialization failed.", e);
        }
    }
}
