package cms.ui;

import cms.service.UserService;

import javax.swing.*;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RegisterFrame extends JFrame implements ActionListener {
    JTextField nameField;
    JTextField emailField;
    JPasswordField passwordField;
    JButton registerButton;
    JButton backButton;
    UserService service;
    public RegisterFrame() {
        service = new UserService();
        setTitle("Student Registration");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new FlowLayout());
        add(new JLabel("Student Registration"));
        add(new JLabel("Name:"));
        nameField = new JTextField(20);
        add(nameField);
        add(new JLabel("Email:"));
        emailField = new JTextField(20);
        add(emailField);
        add(new JLabel("Password:"));
        passwordField = new JPasswordField(20);
        add(passwordField);
        registerButton = new JButton("Register");
        registerButton.addActionListener(this);
        add(registerButton);
        backButton = new JButton("Back to Login");
        backButton.addActionListener(this);
        add(backButton);
        setVisible(true);
    }
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == registerButton) {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields");
                return;
            }
            try {
                boolean registered = service.registerStudent(name, email, password);
                if (registered) {
                    JOptionPane.showMessageDialog(this,"Registration successful. Please log in.");
                    dispose();
                } 
                else {
                    JOptionPane.showMessageDialog(this,"This email is already registered");
                }
            } 
            catch (Exception ex) {
                JOptionPane.showMessageDialog(this,"Registration failed: " + ex.getMessage());
            }
        } else if (e.getSource() == backButton) {
            dispose();
        }
    }
}
