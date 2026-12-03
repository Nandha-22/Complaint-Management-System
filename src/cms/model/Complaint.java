package cms.model;
public class Complaint {
	private int id;
    private String description;
    private String category;
    private String status;
    private String studentEmail;
    private String staffEmail;
    private String date;
    private String studentName;
    public Complaint(int id, String description, String category, String status, String studentEmail, String staffEmail, String date) {
        this.id = id;
        this.description = description;
        this.category = category;
        this.status = status;
        this.studentEmail = studentEmail;
        this.staffEmail = staffEmail;
        this.date = date;
    }
    public int getId() {
        return id;
    }
    public String getDescription() {
        return description;
    }
    public String getCategory() {
        return category;
    }
    public String getStatus() {
        return status;
    }
    public String getStudentEmail() {
        return studentEmail;
    }
    public String getStaffEmail() {
        return staffEmail;
    }

    public String getDate() {
        return date;
    }
    public String getStudentName() {
        return studentName;
    }
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
}
