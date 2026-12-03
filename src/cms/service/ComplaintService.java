package cms.service;

import cms.db.ComplaintRepository;
import cms.model.Complaint;
import cms.model.User;

import java.util.List;

public class ComplaintService {
	 private ComplaintRepository repository;
	    public ComplaintService() {
	        repository = new ComplaintRepository();
	    }
	    public void submitComplaint(Complaint complaint) throws Exception {
	        repository.save(complaint);
	    }
	    public List<Complaint> getComplaints(User user) throws Exception {
	        return repository.getComplaints(user);
	    }
	    public Complaint findComplaintById(int id) throws Exception {
	        return repository.findById(id);
	    }
	    public List<Complaint> getStudentComplaints(String studentEmail) throws Exception {
	        return repository.findById(studentEmail);
	    }
	    public void assignStaff(int complaintId, String staffEmail) throws Exception {
	        repository.assignStaff(complaintId, staffEmail);
	    }
	    public void updateStatus(int complaintId, String status) throws Exception {
	        repository.updateStatus(complaintId, status);
	    }
}

