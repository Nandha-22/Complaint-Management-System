package cms.model;

public class Feedback {
    private int id;
    private int complaintId;
    private String studentEmail;
    private int rating;
    private String comment;

    public Feedback(int id, int complaintId, String studentEmail, int rating, String comment) {
        this.id = id;
        this.complaintId = complaintId;
        this.studentEmail = studentEmail;
        this.rating = rating;
        this.comment = comment;
    }
    public int getId() {
        return id;
    }
    public int getComplaintId() {
        return complaintId;
    }
    public String getStudentEmail() {
        return studentEmail;
    }
    public int getRating() {
        return rating;
    }
    public String getComment() {
        return comment;
    }
}