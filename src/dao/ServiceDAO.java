package dao;

import db.DBConnection;
import model.Service;
import java.sql.*;
import java.util.*;

public class ServiceDAO {

    public boolean add(Service s) {
        String sql = "INSERT INTO services (vehicle_id, service_type, description, cost, service_date, status) VALUES (?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, s.getVehicleId()); ps.setString(2, s.getServiceType());
            ps.setString(3, s.getDescription()); ps.setDouble(4, s.getCost());
            ps.setString(5, s.getServiceDate()); ps.setString(6, s.getStatus());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { System.err.println(e.getMessage()); return false; }
    }

    public boolean update(Service s) {
        String sql = "UPDATE services SET vehicle_id=?, service_type=?, description=?, cost=?, service_date=?, status=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, s.getVehicleId()); ps.setString(2, s.getServiceType());
            ps.setString(3, s.getDescription()); ps.setDouble(4, s.getCost());
            ps.setString(5, s.getServiceDate()); ps.setString(6, s.getStatus());
            ps.setInt(7, s.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { System.err.println(e.getMessage()); return false; }
    }

    public boolean delete(int id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM services WHERE id=?")) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (Exception e) { System.err.println(e.getMessage()); return false; }
    }

    public List<Service> getAll() {
        List<Service> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM services ORDER BY service_date DESC")) {
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { System.err.println(e.getMessage()); }
        return list;
    }

    public List<Service> search(String keyword) {
        List<Service> list = new ArrayList<>();
        String sql = "SELECT * FROM services WHERE service_type LIKE ? OR status LIKE ? OR description LIKE ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            ps.setString(1, k); ps.setString(2, k); ps.setString(3, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { System.err.println(e.getMessage()); }
        return list;
    }

    public List<Map<String, String>> getFullReport() {
        List<Map<String, String>> list = new ArrayList<>();
        String sql = """
            SELECT s.id, s.service_type, s.description, s.cost, s.service_date, s.status,
                   v.make, v.model, v.year, v.plate_number,
                   c.name AS customer_name, c.phone, c.email
            FROM services s
            JOIN vehicles v ON s.vehicle_id = v.id
            JOIN customers c ON v.customer_id = c.id
            ORDER BY s.service_date DESC
        """;
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            while (rs.next()) {
                Map<String, String> row = new LinkedHashMap<>();
                for (int i = 1; i <= meta.getColumnCount(); i++)
                    row.put(meta.getColumnName(i), rs.getString(i));
                list.add(row);
            }
        } catch (Exception e) { System.err.println(e.getMessage()); }
        return list;
    }

    private Service map(ResultSet rs) throws SQLException {
        return new Service(rs.getInt("id"), rs.getInt("vehicle_id"),
                rs.getString("service_type"), rs.getString("description"),
                rs.getDouble("cost"), rs.getString("service_date"), rs.getString("status"));
    }
}