package ui;

import dao.UserDAO;
import model.User;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("Car Management System");
        setSize(380, 280);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);
        main.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Title
        JLabel title = new JLabel("Car Management", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(30, 30, 30));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Form
        JPanel form = new JPanel(new GridLayout(4, 1, 5, 8));
        form.setBackground(Color.WHITE);

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        styleField(usernameField, "Username");
        styleField(passwordField, "Password");

        JButton loginBtn = styledButton("Login", new Color(30, 30, 30), Color.WHITE);
        JButton createBtn = styledButton("Create Account", Color.WHITE, new Color(30, 30, 30));
        createBtn.setBorder(BorderFactory.createLineBorder(new Color(30, 30, 30)));

        form.add(usernameField);
        form.add(passwordField);
        form.add(loginBtn);
        form.add(createBtn);

        loginBtn.addActionListener(e -> login());
        createBtn.addActionListener(e -> createAccount());

        main.add(title, BorderLayout.NORTH);
        main.add(form, BorderLayout.CENTER);
        add(main);
    }

    private void styleField(JTextField field, String placeholder) {
        field.putClientProperty("placeholder", placeholder);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(bg.equals(Color.WHITE));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void login() {
        String u = usernameField.getText().trim();
        String p = new String(passwordField.getPassword()).trim();
        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }
        User user = userDAO.login(u, p);
        if (user != null) {
            dispose();
            new MainFrame(user).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.");
        }
    }

    private void createAccount() {
        String u = usernameField.getText().trim();
        String p = new String(passwordField.getPassword()).trim();
        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }
        if (userDAO.createUser(u, p)) {
            JOptionPane.showMessageDialog(this, "Account created! You can now log in.");
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists or error occurred.");
        }
    }
}