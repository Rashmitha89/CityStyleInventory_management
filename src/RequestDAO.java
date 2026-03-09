import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequestDAO {

    public RequestDAO() {
        createTableIfNotExists();
        ensureShoeIdColumnExists();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS manager_requests (" +
                "request_id SERIAL PRIMARY KEY, " +
                "request_type VARCHAR(50), " +
                "status VARCHAR(20) DEFAULT 'PENDING', " +
                "value DOUBLE PRECISION DEFAULT 0.0, " +
                "shoe_id INTEGER DEFAULT 0, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Error creating table: " + e.getMessage());
        }
    }

    private void ensureShoeIdColumnExists() {
        String sql = "ALTER TABLE manager_requests ADD COLUMN IF NOT EXISTS shoe_id INTEGER DEFAULT 0";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            // Ignore if already exists or other benign error, though strict JDBC might not
            // support 'IF NOT EXISTS' in all versions, PostgreSQL does.
            // Fallback or logging could be added.
            System.out.println("Column Check: " + e.getMessage());
        }
    }

    public int createRequest(String type, double initialValue, int shoeId) {
        String sql = "INSERT INTO manager_requests (request_type, status, value, shoe_id) VALUES (?, 'PENDING', ?, ?) RETURNING request_id";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, type);
            pstmt.setDouble(2, initialValue);
            pstmt.setInt(3, shoeId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("request_id");
            }
        } catch (SQLException e) {
            System.out.println("Error creating request: " + e.getMessage());
        }
        return -1;
    }

    public Request getRequest(int id) {
        String sql = "SELECT * FROM manager_requests WHERE request_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Request(
                        rs.getInt("request_id"),
                        rs.getString("request_type"),
                        rs.getString("status"),
                        rs.getDouble("value"),
                        rs.getInt("shoe_id"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching request: " + e.getMessage());
        }
        return null;
    }

    public List<Request> getPendingRequests() {
        List<Request> list = new ArrayList<>();
        String sql = "SELECT * FROM manager_requests WHERE status = 'PENDING' ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Request(
                        rs.getInt("request_id"),
                        rs.getString("request_type"),
                        rs.getString("status"),
                        rs.getDouble("value"),
                        rs.getInt("shoe_id")));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching pending requests: " + e.getMessage());
        }
        return list;
    }

    public boolean updateRequest(int id, String status, double value) {
        String sql = "UPDATE manager_requests SET status = ?, value = ? WHERE request_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setDouble(2, value);
            pstmt.setInt(3, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating request: " + e.getMessage());
            return false;
        }
    }

    // Inner POJO class
    public static class Request {
        int id;
        String type;
        String status;
        double value;
        int shoeId;

        public Request(int id, String type, String status, double value, int shoeId) {
            this.id = id;
            this.type = type;
            this.status = status;
            this.value = value;
            this.shoeId = shoeId;
        }
    }
}
