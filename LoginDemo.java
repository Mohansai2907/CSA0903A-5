import java.sql.*;

public class LoginDemo {
    // Demonstrates the unsafe query only on a local test database.
    public static boolean unsafeLogin(Connection con, String id, String pwd)
            throws SQLException {
        String sql = "SELECT * FROM users WHERE id='" + id +
                     "' AND pwd='" + pwd + "'";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next();
        }
    }

    public static boolean safeLogin(Connection con, String id, String pwd)
            throws SQLException {
        String sql = "SELECT * FROM users WHERE id=? AND pwd=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, pwd);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
            System.out.println("Unsafe login: " +
                    unsafeLogin(con, "wrong' OR '1'='1", "wrong"));
            System.out.println("Safe login: " +
                    safeLogin(con, "wrong' OR '1'='1", "wrong"));
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
