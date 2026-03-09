import java.sql.*;

public class UserDAO {

    // 1. Logging method
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                );
            }
        } catch (SQLException e) {
            System.out.println("Login Error: " + e.getMessage());
        }
        return null;
    }

    // 2.createCashier method
    public boolean createCashier(String username, String password) {
        // new Cashier role adding through SQL command
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, 'Cashier')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            // If the all data is successfully entered it gives true
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error creating cashier: " + e.getMessage());
            return false;
        }
    }
}