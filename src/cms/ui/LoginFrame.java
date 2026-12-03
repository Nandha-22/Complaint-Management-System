package cms.ui;

import cms.model.User;
import cms.service.UserService;

import javax.swing.*;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame implements ActionListener {
    JTextField emailField;
    JPasswordField passwordField;
    JButton loginButton;
    JButton registerButton;
    UserService service;
    public LoginFrame() {
        service = new UserService();
        setTitle("Complaint Management System - Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new FlowLayout());
        add(new JLabel("Email:"));
        emailField = new JTextField(20);
        add(emailField);
        add(new JLabel("Password:"));
        passwordField = new JPasswordField(20);
        add(passwordField);
        loginButton = new JButton("Login");
        loginButton.addActionListener(this);
        add(loginButton);
        registerButton = new JButton("Register");
        registerButton.addActionListener(this);
        add(registerButton);
        setVisible(true);
    }
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == registerButton) {
            new RegisterFrame();
            return;
        }
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog( this, "Please enter email and password");
            return;
        }
        try {
            User user = service.login(email, password);
            if (user != null) {
                dispose();
                new DashboardFrame(user);
            } else {
                JOptionPane.showMessageDialog( this, "Invalid email or password");
            }
        } 
        catch (Exception ex) {
            JOptionPane.showMessageDialog( this, "Login failed: " + ex.getMessage());
        }
    }
}
