import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SupplierDAO {

    public SupplierDAO() {
        createTable();
        insertDefaultSuppliers();
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS suppliers (" +
                "id SERIAL PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "contact VARCHAR(50), " +
                "email VARCHAR(100))";
        try (java.sql.Connection conn = DBConnection.getConnection();
                java.sql.Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (java.sql.SQLException e) {
            System.out.println("Supplier Table Creation Error: " + e.getMessage());
        }
    }

    private void insertDefaultSuppliers() {
        if (getAllSuppliers().isEmpty()) {
            addSupplier(new Supplier(0, "Global Footwear Ltd.", "011-2345678", "orders@globalfootwear.lk"));
            addSupplier(new Supplier(0, "StepComfort Supplies", "077-1234567", "sales@stepcomfort.com"));
            addSupplier(new Supplier(0, "Premium Shoe Distributors", "071-9876543", "info@psd.lk"));
        }
    }

    public boolean addSupplier(Supplier s) {
        String sql = "INSERT INTO suppliers (name, contact, email) VALUES (?, ?, ?)";
        try (java.sql.Connection conn = DBConnection.getConnection();
                java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, s.getName());
            pstmt.setString(2, s.getContact());
            pstmt.setString(3, s.getEmail());
            return pstmt.executeUpdate() > 0;
        } catch (java.sql.SQLException e) {
            System.out.println("Add Supplier Error: " + e.getMessage());
            return false;
        }
    }

    public java.util.List<Supplier> getAllSuppliers() {
        java.util.List<Supplier> list = new java.util.ArrayList<>();
        String sql = "SELECT * FROM suppliers ORDER BY id";
        try (java.sql.Connection conn = DBConnection.getConnection();
                java.sql.Statement stmt = conn.createStatement();
                java.sql.ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Supplier(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("contact"),
                        rs.getString("email")));
            }
        } catch (java.sql.SQLException e) {
            System.out.println("Get Suppliers Error: " + e.getMessage());
        }
        return list;
    }
}
