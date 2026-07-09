package ui;

import dao.CustomerDAO;
import dao.VehicleDAO;
import model.Customer;
import model.Vehicle;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VehiclePanel extends JPanel {

    private VehicleDAO dao = new VehicleDAO();
    private CustomerDAO customerDAO = new CustomerDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField, makeField, modelField, yearField, plateField;
    private JComboBox<Customer> customerCombo;
    private int selectedId = -1;

    public VehiclePanel() {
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
        JLabel title = new JLabel("Vehicles");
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
        String[] cols = {"ID", "Customer", "Make", "Model", "Year", "Plate"};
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
        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Details"));
        customerCombo = new JComboBox<>();
        loadCustomers();
        makeField  = new JTextField();
        modelField = new JTextField();
        yearField  = new JTextField();
        plateField = new JTextField();
        form.add(new JLabel("Customer:")); form.add(customerCombo);
        form.add(new JLabel("Make:"));     form.add(makeField);
        form.add(new JLabel("Model:"));    form.add(modelField);
        form.add(new JLabel("Year:"));     form.add(yearField);
        form.add(new JLabel("Plate #:"));  form.add(plateField);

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
                makeField.setText((String) tableModel.getValueAt(row, 2));
                modelField.setText((String) tableModel.getValueAt(row, 3));
                yearField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                plateField.setText((String) tableModel.getValueAt(row, 5));
                System.out.println("Row selected, ID = " + selectedId);
            }
        });

        // Add
        addBtn.addActionListener(e -> {
            Vehicle v = buildVehicle(0);
            if (v == null) return;
            if (dao.add(v)) {
                loadData(dao.getAll());
                clearForm();
                JOptionPane.showMessageDialog(this, "Vehicle added successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add. Plate number may already exist.");
            }
        });

        // Update
        updateBtn.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Select a vehicle from the table first.");
                return;
            }
            System.out.println("Updating vehicle with ID: " + selectedId);
            Vehicle v = buildVehicle(selectedId);
            if (v == null) return;
            boolean result = dao.update(v);
            System.out.println("Update result: " + result);
            if (result) {
                loadData(dao.getAll());
                clearForm();
                JOptionPane.showMessageDialog(this, "Vehicle updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update vehicle.");
            }
        });

        // Delete
        deleteBtn.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Select a vehicle from the table first.");
                return;
            }
            System.out.println("Deleting vehicle with ID: " + selectedId);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this vehicle?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean result = dao.delete(selectedId);
                System.out.println("Delete result: " + result);
                if (result) {
                    loadData(dao.getAll());
                    clearForm();
                    JOptionPane.showMessageDialog(this, "Vehicle deleted successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete vehicle.");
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

    private void loadCustomers() {
        customerCombo.removeAllItems();
        for (Customer c : customerDAO.getAll()) customerCombo.addItem(c);
    }

    private Vehicle buildVehicle(int id) {
        Customer customer = (Customer) customerCombo.getSelectedItem();
        if (customer == null) {
            JOptionPane.showMessageDialog(this, "Select a customer.");
            return null;
        }
        String make  = makeField.getText().trim();
        String model = modelField.getText().trim();
        String plate = plateField.getText().trim();
        if (make.isEmpty() || model.isEmpty() || plate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Make, Model and Plate are required.");
            return null;
        }
        int year = 0;
        try {
            year = Integer.parseInt(yearField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid year.");
            return null;
        }
        return new Vehicle(id, customer.getId(), make, model, year, plate);
    }

    private void clearForm() {
        makeField.setText("");
        modelField.setText("");
        yearField.setText("");
        plateField.setText("");
        table.clearSelection();
        selectedId = -1;
    }

    private void loadData(List<Vehicle> list) {
        List<Customer> customers = customerDAO.getAll();
        tableModel.setRowCount(0);
        for (Vehicle v : list) {
            String cName = customers.stream()
                    .filter(c -> c.getId() == v.getCustomerId())
                    .findFirst()
                    .map(Customer::getName)
                    .orElse("Unknown");
            tableModel.addRow(new Object[]{
                    v.getId(), cName, v.getMake(), v.getModel(), v.getYear(), v.getPlateNumber()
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