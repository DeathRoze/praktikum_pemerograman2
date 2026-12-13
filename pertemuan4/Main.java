
import java.sql.*;

public class main {
    public static void main(String[] args) {
        String sql = "SELECT nama, stok FROM barang";

        try (Connection c = database.buka()) {
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println("Nama: " + rs.getString("nama"));
                System.out.println("Stok: " + rs.getInt("stok"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }
}
