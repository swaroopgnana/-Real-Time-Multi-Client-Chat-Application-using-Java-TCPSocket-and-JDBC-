package ui;

import database.UserDAO;
import model.User;
import networking.Client;

import javax.swing.*;
import java.awt.event.*;

public class LoginForm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;

    public LoginForm() {
        setTitle("Login");
        setSize(350, 180);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(40, 20, 80, 25);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(120, 20, 165, 25);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(40, 60, 80, 25);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(120, 60, 165, 25);
        add(passwordField);

        loginButton = new JButton("Login");
        loginButton.setBounds(50, 100, 100, 25);
        add(loginButton);

        registerButton = new JButton("Register");
        registerButton.setBounds(170, 100, 100, 25);
        add(registerButton);

        loginButton.addActionListener(e -> {
    String user = usernameField.getText();
    String pass = new String(passwordField.getPassword());
    UserDAO dao = new UserDAO();
    User loggedInUser = dao.loginUser(user, pass);
    if (loggedInUser != null) {
        try {
            Client client = new Client("localhost", 5000, loggedInUser.getId());
            dispose();
            
            // Prompt the user for Chat Partner ID
            String partnerIdStr = JOptionPane.showInputDialog(
                "Enter Chat Partner's User ID (not your own!):"
            );
            int chatPartnerId = Integer.parseInt(partnerIdStr.trim());
            
            new ChatWindow(loggedInUser, client, chatPartnerId).setVisible(true);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Failed connecting to chat server.");
        }
    } else {
        JOptionPane.showMessageDialog(null, "Invalid credentials");
    }
});

        registerButton.addActionListener(e -> new RegisterForm().setVisible(true));
    }
}
