package ui;

import database.UserDAO;
import model.User;

import javax.swing.*;
import java.awt.event.*;

public class RegisterForm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton registerButton;

    public RegisterForm() {
        setTitle("Register");
        setSize(300, 180);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(30, 20, 80, 25);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(110, 20, 140, 25);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(30, 60, 80, 25);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(110, 60, 140, 25);
        add(passwordField);

        registerButton = new JButton("Register");
        registerButton.setBounds(90, 110, 100, 30);
        add(registerButton);

        registerButton.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword()).trim();

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Fill all fields");
                return;
            }

            User newUser = new User();
            newUser.setUsername(user);
            newUser.setPassword(pass);

            boolean success = new UserDAO().registerUser(newUser);
            if (success) {
                JOptionPane.showMessageDialog(null, "Registration successful! Please login.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(null, "Registration failed or username exists.");
            }
        });
    }
}
