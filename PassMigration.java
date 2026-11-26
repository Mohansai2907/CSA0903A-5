import java.io.*;
import java.nio.file.*;
import java.sql.*;

public class PassMigration {
    public static void main(String[] args) {
        Path file = Paths.get(args.length > 0 ? args[0] : "passes.csv");
        String sql = "INSERT INTO bus_pass(pass_id, reg_no, name, route_no, amount) " +
                     "VALUES (?, ?, ?, ?, ?)";

        int loaded = 0, failed = 0;
        try (Connection con = DBConnection.getConnection();
             BufferedReader br = Files.newBufferedReader(file);
             PreparedStatement ps = con.prepareStatement(sql)) {

            con.setAutoCommit(false);
            String line;
            int lineNo = 0;

            while ((line = br.readLine()) != null) {
                lineNo++;
                String[] p = line.split(",", -1);
                try {
                    if (p.length != 5) throw new IllegalArgumentException("wrong field count");
                    int route = Integer.parseInt(p[3]);
                    double amount = Double.parseDouble(p[4]);

                    ps.setString(1, p[0]);
                    ps.setString(2, p[1]);
                    ps.setString(3, p[2]);
                    ps.setInt(4, route);
                    ps.setDouble(5, amount);
                    ps.addBatch();
                    loaded++;

                    if (loaded % 1000 == 0) ps.executeBatch();
                } catch (RuntimeException ex) {
                    failed++;
                    System.out.println("Failed line " + lineNo + ": " +
                            ex.getMessage() + " -> " + line);
                }
            }

            ps.executeBatch();
            con.commit();
            System.out.println("Successfully loaded: " + loaded);
            System.out.println("Invalid records: " + failed);

            DatabaseMetaData md = con.getMetaData();
            System.out.println("Database: " + md.getDatabaseProductName());
            System.out.println("Driver: " + md.getDriverName());
            System.out.println("Driver version: " + md.getDriverVersion());

            try (ResultSet tables = md.getTables(null, null, "%",
                    new String[]{"TABLE"})) {
                System.out.println("Tables:");
                while (tables.next())
                    System.out.println(tables.getString("TABLE_NAME"));
            }
        } catch (Exception e) {
            System.out.println("Migration failed: " + e.getMessage());
        }
    }
}
