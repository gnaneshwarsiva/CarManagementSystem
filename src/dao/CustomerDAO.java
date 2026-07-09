package dao;

import db.DBConnection;
import model.Customer;
import java.sql.*;
import java.util.*;

public class CustomerDAO {

    public boolean add(Customer c) {
        String sql = "INSERT INTO customers (name, phone, email, address) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getName()); ps.setString(2, c.getPhone());
            ps.setString(3, c.getEmail()); ps.setString(4, c.getAddress());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { System.err.println(e.getMessage()); return false; }
    }

    public boolean update(Customer c) {
        String sql = "UPDATE customers SET name=?, phone=?, email=?, address=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getName()); ps.setString(2, c.getPhone());
            ps.setString(3, c.getEmail()); ps.setString(4, c.getAddress());
            ps.setInt(5, c.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { System.err.println(e.getMessage()); return false; }
    }

    public boolean delete(int id) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM customers WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { System.err.println(e.getMessage()); return false; }
    }

    public List<Customer> getAll() {
        List<Customer> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM customers ORDER BY name")) {
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { System.err.println(e.getMessage()); }
        return list;
    }

    public List<Customer> search(String keyword) {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customers WHERE name LIKE ? OR phone LIKE ? OR email LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            ps.setString(1, k); ps.setString(2, k); ps.setString(3, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { System.err.println(e.getMessage()); }
        return list;
    }

    private Customer map(ResultSet rs) throws SQLException {
        return new Customer(rs.getInt("id"), rs.getString("name"),
                rs.getString("phone"), rs.getString("email"), rs.getString("address"));
    }
}