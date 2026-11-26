import java.sql.*;
import java.util.*;

public class InsertComparison {
    static List<String[]> makeRows(int n) {
        List<String[]> rows = new ArrayList<>();
        for (int i = 1; i <= n; i++)
            rows.add(new String[]{"P" + i, "19231" + String.format("%04d", i),
                    "Student" + i, String.valueOf((i % 20) + 1),
                    "4500.0"});
        return rows;
    }

    static long runStatement(Connection con, List<String[]> rows)
            throws SQLException {
        long start = System.currentTimeMillis();
        try (Statement st = con.createStatement()) {
            for (String[] p : rows) {
                String sql = "INSERT INTO bus_pass VALUES ('" + p[0] + "','" +
                        p[1] + "','" + p[2] + "'," + p[3] + "," + p[4] + ")";
                st.executeUpdate(sql);
            }
        }
        return System.currentTimeMillis() - start;
    }

    static long runPrepared(Connection con, List<String[]> rows)
            throws SQLException {
        long start = System.currentTimeMillis();
        String sql = "INSERT INTO bus_pass VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (String[] p : rows) {
                ps.setString(1, p[0]); ps.setString(2, p[1]);
                ps.setString(3, p[2]); ps.setInt(4, Integer.parseInt(p[3]));
                ps.setDouble(5, Double.parseDouble(p[4]));
                ps.executeUpdate();
            }
        }
        return System.currentTimeMillis() - start;
    }

    static long runBatch(Connection con, List<String[]> rows)
            throws SQLException {
        long start = System.currentTimeMillis();
        String sql = "INSERT INTO bus_pass VALUES (?,?,?,?,?)";
        boolean old = con.getAutoCommit();
        con.setAutoCommit(false);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 0;
            for (String[] p : rows) {
                ps.setString(1, p[0]); ps.setString(2, p[1]);
                ps.setString(3, p[2]); ps.setInt(4, Integer.parseInt(p[3]));
                ps.setDouble(5, Double.parseDouble(p[4]));
                ps.addBatch();
                if (++i % 1000 == 0) ps.executeBatch();
            }
            ps.executeBatch();
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(old);
        }
        return System.currentTimeMillis() - start;
    }

    public static void main(String[] args) {
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 1000;
        try (Connection con = DBConnection.getConnection()) {
            System.out.println("Use a fresh/empty table for each test.");
            System.out.println("Rows: " + n);
            System.out.println("Statement: " +
                    runStatement(con, makeRows(n)) + " ms");
            System.out.println("PreparedStatement: " +
                    runPrepared(con, makeRows(n)) + " ms");
            System.out.println("Batch transaction: " +
                    runBatch(con, makeRows(n)) + " ms");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
