import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ShoeDAO {

    public ShoeDAO() {
        ensureColumns();
    }

    private void ensureColumns() {
        String sql = "ALTER TABLE shoes ADD COLUMN IF NOT EXISTS promotional_price DOUBLE PRECISION DEFAULT 0.0";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Column Check Error: " + e.getMessage());
        }
    }

    // 1. inserting the shoe data (Insert)
    public boolean addShoe(Shoe shoe) {
        String sql = "INSERT INTO shoes (model, brand, size_range, color, price, promotional_price, stock_count) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, shoe.getModel());
            pstmt.setString(2, shoe.getBrand());
            pstmt.setString(3, shoe.getSizeRange());
            pstmt.setString(4, shoe.getColor());
            pstmt.setDouble(5, shoe.getPrice());
            pstmt.setDouble(6, shoe.getPromotionalPrice());
            pstmt.setInt(7, shoe.getStockCount());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Insert Error: " + e.getMessage());
            return false;
        }
    }

    // 2.Getting all shoes (Read)
    public List<Shoe> getAllShoes() {
        List<Shoe> shoeList = new ArrayList<>();
        String sql = "SELECT * FROM shoes";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                shoeList.add(new Shoe(
                        rs.getInt("shoe_id"),
                        rs.getString("model"),
                        rs.getString("brand"),
                        rs.getString("size_range"),
                        rs.getString("color"),
                        rs.getDouble("price"),
                        rs.getDouble("promotional_price"),
                        rs.getInt("stock_count")));
            }
        } catch (SQLException e) {
            System.out.println("Fetch Error: " + e.getMessage());
        }
        return shoeList;
    }

    // 3.shoe Search
    public List<Shoe> searchShoes(String keyword) {
        List<Shoe> shoeList = new ArrayList<>();
        String sql = "SELECT * FROM shoes WHERE model ILIKE ? OR brand ILIKE ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                shoeList.add(new Shoe(
                        rs.getInt("shoe_id"),
                        rs.getString("model"),
                        rs.getString("brand"),
                        rs.getString("size_range"),
                        rs.getString("color"),
                        rs.getDouble("price"),
                        rs.getDouble("promotional_price"),
                        rs.getInt("stock_count")));
            }
        } catch (SQLException e) {
            System.out.println("Search Error: " + e.getMessage());
        }
        return shoeList;
    }

    // 4. Returns Processing (Precise Matching)
    public boolean processReturn(String model, String brand, String size, String color, int qty) {
        String sql = "UPDATE shoes SET stock_count = stock_count + ? " +
                "WHERE model ILIKE ? AND brand ILIKE ? AND size_range = ? AND color ILIKE ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, qty);
            pstmt.setString(2, model);
            pstmt.setString(3, brand);
            pstmt.setString(4, size);
            pstmt.setString(5, color);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Return Error: " + e.getMessage());
            return false;
        }
    }

    // Manager only Edit & Update

    // 5. (Update)
    public boolean updateShoe(Shoe shoe) {
        // Update all fields including promotional_price
        String sql = "UPDATE shoes SET model=?, brand=?, size_range=?, color=?, price=?, promotional_price=?, stock_count=? WHERE shoe_id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, shoe.getModel());
            pstmt.setString(2, shoe.getBrand());
            pstmt.setString(3, shoe.getSizeRange());
            pstmt.setString(4, shoe.getColor());
            pstmt.setDouble(5, shoe.getPrice());
            pstmt.setDouble(6, shoe.getPromotionalPrice());
            pstmt.setInt(7, shoe.getStockCount());
            pstmt.setInt(8, shoe.getShoeID());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Update Error: " + e.getMessage());
            return false;
        }
    }

    // 6. Bulk Price Updates
    public boolean updateBulkPricing(String brand, double percentage) {
        String sql = "UPDATE shoes SET price = price + (price * ? / 100) WHERE brand ILIKE ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, percentage);
            pstmt.setString(2, brand);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // 7. Stock Level Adjustments
    public boolean adjustStockLevel(String model, int newQty) {
        String sql = "UPDATE shoes SET stock_count = ? WHERE model ILIKE ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newQty);
            pstmt.setString(2, "%" + model + "%");
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // 8. Reduce Stock for Checkout
    public boolean reduceStock(int shoeID, int quantity) {
        String sql = "UPDATE shoes SET stock_count = stock_count - ? WHERE shoe_id = ? AND stock_count >= ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, shoeID);
            pstmt.setInt(3, quantity); // Ensure specific sufficient stock
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Checkout Error: " + e.getMessage());
            return false;
        }
    }

    // 9. Increase Stock (For Returns/Restock)
    public boolean increaseStock(int shoeID, int quantity) {
        String sql = "UPDATE shoes SET stock_count = stock_count + ? WHERE shoe_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, shoeID);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Restock Error: " + e.getMessage());
            return false;
        }
    }

    // 10. Fetch Unique Brands
    public List<String> getUniqueBrands() {
        List<String> brands = new ArrayList<>();
        String sql = "SELECT DISTINCT brand FROM shoes ORDER BY brand";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                brands.add(rs.getString("brand"));
            }
        } catch (SQLException e) {
            System.out.println("Brand Fetch Error: " + e.getMessage());
        }
        return brands;
    }
}