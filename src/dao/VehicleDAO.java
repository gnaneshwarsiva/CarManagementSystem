package dao;

import db.DBConnection;
import model.Vehicle;
import java.sql.*;
import java.util.*;

public class VehicleDAO {

    public boolean add(Vehicle v) {
        String sql = "INSERT INTO vehicles (customer_id, make, model, year, plate_number) VALUES (?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, v.getCustomerId()); ps.setString(2, v.getMake());
            ps.setString(3, v.getModel()); ps.setInt(4, v.getYear());
            ps.setString(5, v.getPlateNumber());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { System.err.println(e.getMessage()); return false; }
    }

    public boolean update(Vehicle v) {
        String sql = "UPDATE vehicles SET customer_id=?, make=?, model=?, year=?, plate_number=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, v.getCustomerId()); ps.setString(2, v.getMake());
            ps.setString(3, v.getModel()); ps.setInt(4, v.getYear());
            ps.setString(5, v.getPlateNumber()); ps.setInt(6, v.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { System.err.println(e.getMessage()); return false; }
    }

    public boolean delete(int id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM vehicles WHERE id=?")) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (Exception e) { System.err.println(e.getMessage()); return false; }
    }

    public List<Vehicle> getAll() {
        List<Vehicle> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM vehicles")) {
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { System.err.println(e.getMessage()); }
        return list;
    }

    public List<Vehicle> search(String keyword) {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE make LIKE ? OR model LIKE ? OR plate_number LIKE ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            ps.setString(1, k); ps.setString(2, k); ps.setString(3, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { System.err.println(e.getMessage()); }
        return list;
    }

    public List<Vehicle> getByCustomer(int customerId) {
        List<Vehicle> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM vehicles WHERE customer_id=?")) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { System.err.println(e.getMessage()); }
        return list;
    }

    private Vehicle map(ResultSet rs) throws SQLException {
        return new Vehicle(rs.getInt("id"), rs.getInt("customer_id"), rs.getString("make"),
                rs.getString("model"), rs.getInt("year"), rs.getString("plate_number"));
    }
}