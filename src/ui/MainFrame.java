package ui;

import model.User;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("Car Management System");
        setSize(950, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(25, 25, 25));
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel appName = new JLabel("  CarManager");
        appName.setFont(new Font("SansSerif", Font.BOLD, 15));
        appName.setForeground(Color.WHITE);
        appName.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        sidebar.add(appName);

        String[] menus = {"Customers", "Vehicles", "Services", "Reports"};
        String[] cards  = {"CUSTOMERS", "VEHICLES", "SERVICES", "REPORTS"};

        for (int i = 0; i < menus.length; i++) {
            final String card = cards[i];
            JButton btn = sidebarButton(menus[i]);
            btn.addActionListener(e -> cardLayout.show(contentPanel, card));
            sidebar.add(btn);
        }

        sidebar.add(Box.createVerticalGlue());

        JLabel userLabel = new JLabel("  " + currentUser.getUsername());
        userLabel.setForeground(new Color(150, 150, 150));
        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sidebar.add(userLabel);

        JButton logoutBtn = sidebarButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        sidebar.add(logoutBtn);

        // Content
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);

        contentPanel.add(new CustomerPanel(), "CUSTOMERS");
        contentPanel.add(new VehiclePanel(), "VEHICLES");
        contentPanel.add(new ServicePanel(), "SERVICES");
        contentPanel.add(new ReportPanel(), "REPORTS");

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JButton sidebarButton(String text) {
        JButton btn = new JButton("  " + text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setForeground(new Color(200, 200, 200));
        btn.setBackground(new Color(25, 25, 25));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(50, 50, 50));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(25, 25, 25));
            }
        });
        return btn;
    }
}