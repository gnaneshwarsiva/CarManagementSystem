package ui;

import dao.CustomerDAO;
import dao.ServiceDAO;
import dao.VehicleDAO;
import model.Customer;
import model.Service;
import model.Vehicle;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ServicePanel extends JPanel {

    private ServiceDAO dao = new ServiceDAO();
    private VehicleDAO vehicleDAO = new VehicleDAO();
    private CustomerDAO customerDAO = new CustomerDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField, typeField, descField, costField, dateField;
    private JComboBox<Vehicle> vehicleCombo;
    private JComboBox<String> statusCombo;
    private int selectedId = -1;

    public ServicePanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
        loadData(dao.getAll());
    }

    private void initUI() {
        // Top bar
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(Color.WHITE);
        JLabel title = new JLabel("Services");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        searchField = new JTextField(20);
        JButton searchBtn = actionButton("Search");
        JButton clearBtn  = actionButton("Clear");
        searchBtn.addActionListener(e -> loadData(dao.search(searchField.getText())));
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadData(dao.getAll());
        });
        JPanel sp = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        sp.setBackground(Color.WHITE);
        sp.add(searchField);
        sp.add(searchBtn);
        sp.add(clearBtn);
        top.add(title, BorderLayout.WEST);
        top.add(sp, BorderLayout.EAST);

        // Table
        String[] cols = {"ID", "Vehicle", "Type", "Cost", "Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setSelectionBackground(new Color(230, 230, 230));
        table.setGridColor(new Color(240, 240, 240));
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Form
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Details"));
        vehicleCombo = new JComboBox<>();
        statusCombo  = new JComboBox<>(new String[]{"Pending", "In Progress", "Completed", "Cancelled"});
        typeField  = new JTextField();
        descField  = new JTextField();
        costField  = new JTextField();
        dateField  = new JTextField();
        dateField.setToolTipText("YYYY-MM-DD");
        loadVehicles();
        form.add(new JLabel("Vehicle:"));           form.add(vehicleCombo);
        form.add(new JLabel("Service Type:"));      form.add(typeField);
        form.add(new JLabel("Description:"));       form.add(descField);
        form.add(new JLabel("Cost:"));              form.add(costField);
        form.add(new JLabel("Date (YYYY-MM-DD):")); form.add(dateField);
        form.add(new JLabel("Status:"));            form.add(statusCombo);

        // Buttons — small and compact
        JButton addBtn    = actionButton("Add");
        JButton updateBtn = actionButton("Update");
        JButton deleteBtn = actionButton("Delete");

        Dimension btnSize = new Dimension(100, 28);
        addBtn.setPreferredSize(btnSize);
        updateBtn.setPreferredSize(btnSize);
        deleteBtn.setPreferredSize(btnSize);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        btnRow.setBackground(Color.WHITE);
        btnRow.add(addBtn);
        btnRow.add(updateBtn);
        btnRow.add(deleteBtn);

        // Table row click — store ID separately
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = (Integer) tableModel.getValueAt(row, 0);
                typeField.setText((String) tableModel.getValueAt(row, 2));
                costField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                dateField.setText((String) tableModel.getValueAt(row, 4));
                statusCombo.setSelectedItem(tableModel.getValueAt(row, 5));
                System.out.println("Row selected, ID = " + selectedId);
            }
        });

        // Add
        addBtn.addActionListener(e -> {
            Service s = buildService(0);
            if (s == null) return;
            if (dao.add(s)) {
                loadData(dao.getAll());
                clearForm();
                JOptionPane.showMessageDialog(this, "Service added successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add service.");
            }
        });

        // Update
        updateBtn.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Select a service from the table first.");
                return;
            }
            System.out.println("Updating service with ID: " + selectedId);
            Service s = buildService(selectedId);
            if (s == null) return;
            boolean result = dao.update(s);
            System.out.println("Update result: " + result);
            if (result) {
                loadData(dao.getAll());
                clearForm();
                JOptionPane.showMessageDialog(this, "Service updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update service.");
            }
        });

        // Delete
        deleteBtn.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Select a service from the table first.");
                return;
            }
            System.out.println("Deleting service with ID: " + selectedId);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this service?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean result = dao.delete(selectedId);
                System.out.println("Delete result: " + result);
                if (result) {
                    loadData(dao.getAll());
                    clearForm();
                    JOptionPane.showMessageDialog(this, "Service deleted successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete service.");
                }
            }
        });

        // Right panel
        JPanel right = new JPanel(new BorderLayout(0, 0));
        right.setBackground(Color.WHITE);
        right.setPreferredSize(new Dimension(300, 0));
        right.add(form, BorderLayout.NORTH);
        right.add(btnRow, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
    }

    private void loadVehicles() {
        vehicleCombo.removeAllItems();
        for (Vehicle v : vehicleDAO.getAll()) vehicleCombo.addItem(v);
    }

    private Service buildService(int id) {
        Vehicle v = (Vehicle) vehicleCombo.getSelectedItem();
        if (v == null) {
            JOptionPane.showMessageDialog(this, "Select a vehicle.");
            return null;
        }
        String type = typeField.getText().trim();
        String date = dateField.getText().trim();
        if (type.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Service type and date are required.");
            return null;
        }
        double cost = 0;
        try {
            cost = Double.parseDouble(costField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid cost.");
            return null;
        }
        return new Service(id, v.getId(), type, descField.getText().trim(),
                cost, date, (String) statusCombo.getSelectedItem());
    }

    private void clearForm() {
        typeField.setText("");
        descField.setText("");
        costField.setText("");
        dateField.setText("");
        statusCombo.setSelectedIndex(0);
        table.clearSelection();
        selectedId = -1;
    }

    private void loadData(List<Service> list) {
        List<Vehicle> vehicles = vehicleDAO.getAll();
        tableModel.setRowCount(0);
        for (Service s : list) {
            String vPlate = vehicles.stream()
                    .filter(v -> v.getId() == s.getVehicleId())
                    .findFirst()
                    .map(Vehicle::getPlateNumber)
                    .orElse("Unknown");
            tableModel.addRow(new Object[]{
                    s.getId(), vPlate, s.getServiceType(),
                    s.getCost(), s.getServiceDate(), s.getStatus()
            });
        }
    }

    private JButton actionButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setBackground(new Color(30, 30, 30));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}