package cms.service;

import cms.db.FeedbackRepository;

public class CredibilityService {
    private FeedbackRepository repository;
    public CredibilityService() {
        repository = new FeedbackRepository();
    }
    public void submitFeedback(int complaintId, String studentEmail, int rating, String comment) throws Exception {
        repository.saveFeedback(complaintId, studentEmail, rating, comment);
    }
    public double getScore(int complaintId) throws Exception {
        return repository.getCredibilityScore(complaintId);
    }
    public int getFeedbackCount(int complaintId) throws Exception {
        return repository.getFeedbackCount(complaintId);
    }
    public String getLabel(double score) {
        if (score < 0) {
            return "Not yet rated";
        } else if (score >= 70) {
            return "High credibility";
        } else if (score >= 40) {
            return "Moderate credibility";
        } else {
            return "Review required";
        }
    }
    public boolean needsReview(double score) {
        return score >= 0 && score < 40;
    }
}
