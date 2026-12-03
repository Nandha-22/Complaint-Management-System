package cms.ui;
import cms.model.User;
import cms.model.Complaint;
import cms.service.ComplaintService;
import cms.service.UserService;
import cms.service.CredibilityService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;
public class DashboardFrame extends JFrame implements ActionListener {
    User user;
    ComplaintService service;
    UserService userService;
    CredibilityService credibilityService;
    JTextField descriptionField;
    JTextField searchField;
    JComboBox<String> categoryBox;
    JComboBox<String> statusFilterBox;
    JComboBox<String> staffBox;
    JButton submitButton;
    JButton searchButton;
    JButton showAllButton;
    JButton detailsButton;
    JButton assignButton;
    JButton addStaffButton;
    JButton startButton;
    JButton resolveButton;
    JButton logoutButton;
    JButton feedbackButton;
    JButton reviewButton;
    JLabel summaryLabel;
    JTable complaintTable;
    DefaultTableModel tableModel;
    String currentKeyword = "";
    public DashboardFrame(User user) {
        this.user = user;
        service = new ComplaintService();
        userService = new UserService();
        credibilityService = new CredibilityService();
        setTitle("Complaint Management System");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new FlowLayout());
        add(new JLabel("Complaint Management System"));
        add(new JLabel("Logged in as: " + user.getEmail() + " (" + user.getRole() + ")"));
        logoutButton = new JButton("Logout");
        logoutButton.addActionListener(this);
        add(logoutButton);
        if (user.getRole().equals("STUDENT")) {
            add(new JLabel("Complaint Description:"));
            descriptionField = new JTextField(20);
            add(descriptionField);
            add(new JLabel("Category:"));
            categoryBox = new JComboBox<>(new String[]{"Infrastructure", "Academic", "Hostel", "Other"});
            add(categoryBox);
            submitButton = new JButton("Submit Complaint");
            submitButton.addActionListener(this);
            add(submitButton);
            feedbackButton = new JButton("Give Feedback");
            feedbackButton.addActionListener(this);
            add(feedbackButton);
        }
        add(new JLabel("Search (ID or Student Name):"));
        searchField = new JTextField(12);
        add(searchField);
        searchButton = new JButton("Search");
        searchButton.addActionListener(this);
        add(searchButton);
        showAllButton = new JButton("Show All");
        showAllButton.addActionListener(this);
        add(showAllButton);
        add(new JLabel("Status:"));
        statusFilterBox = new JComboBox<>(new String[]{"ALL", "PENDING", "ONGOING", "RESOLVED"});
        statusFilterBox.addActionListener(this);
        add(statusFilterBox);
        detailsButton = new JButton("View Details");
        detailsButton.addActionListener(this);
        add(detailsButton);
        if (user.getRole().equals("ADMIN")) {
            add(new JLabel("Assign to Staff:"));
            staffBox = new JComboBox<>();
            loadStaffList();
            add(staffBox);
            assignButton = new JButton("Assign Staff");
            assignButton.addActionListener(this);
            add(assignButton);
            addStaffButton = new JButton("Add Staff");
            addStaffButton.addActionListener(this);
            add(addStaffButton);
            reviewButton = new JButton("Review Low-Credibility Complaints");
            reviewButton.addActionListener(this);
            add(reviewButton);
        }
        if (user.getRole().equals("STAFF")) {
            startButton = new JButton( "Start Working (Pending -> Ongoing)" );
            startButton.addActionListener(this);
            add(startButton);
            resolveButton = new JButton("Mark Resolved");
            resolveButton.addActionListener(this);
            add(resolveButton);
        }
        summaryLabel = new JLabel("");
        add(summaryLabel);
        String[] columns = { "ID", "Description","Category","Status", "Student Name", "Student Email", "Staff Email", "Date", "Credibility Score", "Credibility Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        complaintTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(complaintTable);
        scrollPane.setPreferredSize(new java.awt.Dimension(1150, 350));
        add(scrollPane);
        refreshTable();
        setVisible(true);
    }
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == submitButton) {
            submitComplaint();
        } else if (e.getSource() == searchButton) {
            currentKeyword = searchField.getText().trim();
            refreshTable();
        } else if (e.getSource() == showAllButton) {
            searchField.setText("");
            currentKeyword = "";
            statusFilterBox.setSelectedItem("ALL");
            refreshTable();
        } else if (e.getSource() == statusFilterBox) {
            refreshTable();
        } else if (e.getSource() == detailsButton) {
            showDetails();
        } else if (e.getSource() == assignButton) {
            assignStaff();
        } else if (e.getSource() == addStaffButton) {
            addStaff();
        } else if (e.getSource() == startButton) {
            changeStatus("PENDING", "ONGOING");
        } else if (e.getSource() == resolveButton) {
            changeStatus("ONGOING", "RESOLVED");
        } else if (e.getSource() == feedbackButton) {
            giveFeedback();
        } else if (e.getSource() == reviewButton) {
            reviewLowCredibility();
        } else if (e.getSource() == logoutButton) {
            dispose();
            new LoginFrame();
        }
    }
    private void submitComplaint() {
        String description = descriptionField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter complaint description");
            return;
        }
        try {
            Complaint complaint = new Complaint(0, description, category, "PENDING", user.getEmail(), null, LocalDate.now().toString());
            service.submitComplaint(complaint);
            JOptionPane.showMessageDialog(this, "Complaint submitted successfully");
            descriptionField.setText("");
            refreshTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
    private void showDetails() {
        int row = complaintTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a complaint from the table");
            return;
        }
        String details = "ID: " + tableModel.getValueAt(row, 0) + "\nCategory: " + tableModel.getValueAt(row, 2) + "\nStatus: " + tableModel.getValueAt(row, 3)  + "\nStudent: " + tableModel.getValueAt(row, 4) + " (" + tableModel.getValueAt(row, 5) + ")" + "\nStaff: " + tableModel.getValueAt(row, 6) + "\nDate: " + tableModel.getValueAt(row, 7) + "\nCredibility Score: "  + tableModel.getValueAt(row, 8) + "\nCredibility Status: " + tableModel.getValueAt(row, 9) + "\n\nDescription:\n" + tableModel.getValueAt(row, 1);
        JTextArea area = new JTextArea(details, 12, 40);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),"Complaint Details",JOptionPane.PLAIN_MESSAGE);
    }
    private void assignStaff() {
        int row = complaintTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a complaint from the table");
            return;
        }
        String email = (String) staffBox.getSelectedItem();
        if (email == null) {
            JOptionPane.showMessageDialog( this, "No staff available. Click 'Add Staff' first.");
            return;
        }
        if (tableModel.getValueAt(row, 3).equals("RESOLVED")) {
            JOptionPane.showMessageDialog( this, "This complaint is already resolved" );
            return;
        }
        try {
            int id = Integer.parseInt( String.valueOf(tableModel.getValueAt(row, 0)));
            service.assignStaff(id, email);
            JOptionPane.showMessageDialog(this, "Complaint assigned to " + email);
            refreshTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog( this, "Error: " + ex.getMessage());
        }
    }
    private void addStaff() {
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        Object[] fields = {"Name:", nameField, "Email:", emailField, "Password:", passwordField};
        int result = JOptionPane.showConfirmDialog(this, fields, "Add Staff", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields");
            return;
        }
        try {
            boolean added = userService.registerUser(name, email, password, "STAFF");
            if (added) {
                JOptionPane.showMessageDialog( this, "Staff added successfully" );
                loadStaffList();
            } else {
                JOptionPane.showMessageDialog( this, "This email is already registered" );
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog( this, "Error: " + ex.getMessage());
        }
    }
    private void changeStatus(String requiredStatus, String newStatus) {
        int row = complaintTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a complaint from the table");
            return;
        }
        String currentStatus = String.valueOf(tableModel.getValueAt(row, 3));
        if (!currentStatus.equals(requiredStatus)) {
            JOptionPane.showMessageDialog(this, "Only " + requiredStatus + " complaints can be changed to " + newStatus + ".\nThis complaint is " + currentStatus + "." );
            return;
        }
        try {
            int id = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)) );
            service.updateStatus(id, newStatus);
            JOptionPane.showMessageDialog( this, "Complaint status is now " + newStatus);
            refreshTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage() );
        }
    }
    private void loadStaffList() {
        staffBox.removeAllItems();
        try {
            for (String email : userService.getStaffEmails()) {
                staffBox.addItem(email);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog( this, "Unable to load staff: " + ex.getMessage());
        }
    }
    private void giveFeedback() {
        String input = JOptionPane.showInputDialog(this, "Enter the ID of another student's complaint:");
        if (input == null) {
            return;
        }
        int complaintId;
        try {
            complaintId = Integer.parseInt(input.trim());
            if (complaintId <= 0) {
                JOptionPane.showMessageDialog(this, "Enter a valid complaint ID");
                return;
            }
        } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Complaint ID must be a number");
            return;
        }
        Object[] options = {"Credible","Partially Credible","Not Credible"};
        int choice = JOptionPane.showOptionDialog( this, "How credible do you think this complaint is?","Complaint Feedback", JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null, options, options[0]);
        if (choice == -1) {
            return;
        }
        int rating;
        if (choice == 0) {
            rating = 100;
        } else if (choice == 1) {
            rating = 50;
        } else {
            rating = 0;
        }
        String comment = JOptionPane.showInputDialog(this, "Enter an optional comment:");
        if (comment == null) {
            comment = "";
        }
        try {
            credibilityService.submitFeedback(complaintId, user.getEmail(), rating, comment.trim());
            JOptionPane.showMessageDialog(this, "Feedback submitted successfully");
            refreshTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog( this, "Unable to submit feedback: " + ex.getMessage());
        }
    }
    private void reviewLowCredibility() {
        try {
            List<Complaint> complaints = service.getComplaints(user);
            StringBuilder report = new StringBuilder();
            for (Complaint c : complaints) {
                double score = credibilityService.getScore(c.getId());
                if (credibilityService.needsReview(score)) {
                    report.append("Complaint ID: ").append(c.getId()).append("\nDescription: ").append(c.getDescription()).append("\nCredibility Score: ").append(String.format("%.1f", score)).append("/100").append("\nFeedback Count: ").append(credibilityService.getFeedbackCount(c.getId())).append("\n--------------------------\n");
                }
            }
            if (report.length() == 0) {
                JOptionPane.showMessageDialog( this,"No complaints currently require credibility review." );
                return;
            }
            JTextArea area = new JTextArea(report.toString(), 18, 50);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(this,new JScrollPane(area), "Complaints Requiring Review",JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,"Unable to review complaints: " + ex.getMessage());
        }
    }
    private void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<Complaint> complaints = service.getComplaints(user);
            String statusFilter =
                    (String) statusFilterBox.getSelectedItem();
            int pending = 0;
            int ongoing = 0;
            int resolved = 0;
            int unassigned = 0;
            for (Complaint c : complaints) {
                if (c.getStatus().equals("PENDING")) {
                    pending++;
                } else if (c.getStatus().equals("ONGOING")) {
                    ongoing++;
                } else if (c.getStatus().equals("RESOLVED")) {
                    resolved++;
                }
                if (c.getStaffEmail() == null && !c.getStatus().equals("RESOLVED")) {
                    unassigned++;
                }
                if (!statusFilter.equals("ALL") && !c.getStatus().equals(statusFilter)) {
                    continue;
                }
                if (!currentKeyword.isEmpty() && !matchesSearch(c)) {
                    continue;
                }
                String staff = c.getStaffEmail();
                if (staff == null) {
                    staff = "Not assigned";
                }
                double score = credibilityService.getScore(c.getId());
                String scoreText;
                String credibilityStatus;
                if (score < 0) {
                    scoreText = "Not rated";
                    credibilityStatus = "Not yet rated";
                } else {
                    scoreText = String.format("%.1f", score);
                    credibilityStatus = credibilityService.getLabel(score);
                }
                Object[] row = {c.getId(), c.getDescription(),c.getCategory(),c.getStatus(),c.getStudentName(),c.getStudentEmail(),staff, c.getDate(), scoreText,credibilityStatus};
                tableModel.addRow(row);
            }
            summaryLabel.setText("Total: " + complaints.size() + " | Pending: " + pending + " | Ongoing: " + ongoing+ " | Resolved: " + resolved+ " | Unresolved & not assigned: " + unassigned );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog( this, "Unable to load complaints: " + ex.getMessage() );
        }
    }
    private boolean matchesSearch(Complaint c) {
        String keyword = currentKeyword.toLowerCase();
        if (String.valueOf(c.getId()).equals(keyword)) {
            return true;
        }
        return c.getStudentName() != null && c.getStudentName().toLowerCase().contains(keyword);
    }
}