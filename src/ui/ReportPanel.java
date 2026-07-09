package ui;

import dao.ServiceDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class ReportPanel extends JPanel {

    private ServiceDAO dao = new ServiceDAO();
    private DefaultTableModel tableModel;

    public ReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
        loadReport();
    }

    private void initUI() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        JLabel title = new JLabel("Full Service Report");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        refreshBtn.setBackground(new Color(30, 30, 30));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.addActionListener(e -> loadReport());
        top.add(title, BorderLayout.WEST);
        top.add(refreshBtn, BorderLayout.EAST);

        String[] cols = {"Service ID", "Customer", "Phone", "Email",
                "Vehicle", "Plate", "Service Type", "Description", "Cost", "Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setSelectionBackground(new Color(230, 230, 230));
        table.setGridColor(new Color(240, 240, 240));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadReport() {
        tableModel.setRowCount(0);
        List<Map<String, String>> report = dao.getFullReport();
        for (Map<String, String> row : report) {
            String vehicle = row.get("year") + " " + row.get("make") + " " + row.get("model");
            tableModel.addRow(new Object[]{
                    row.get("id"), row.get("customer_name"), row.get("phone"), row.get("email"),
                    vehicle, row.get("plate_number"), row.get("service_type"),
                    row.get("description"), row.get("cost"), row.get("service_date"), row.get("status")
            });
        }
    }
}