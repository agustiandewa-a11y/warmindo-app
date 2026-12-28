import dao.Koneksi;
import java.sql.Connection;
import java.sql.SQLException;

public class App {
    public static void main(String[] args) {
        try (Connection conn = Koneksi.getKoneksi()) {
            System.out.println("Koneksi berhasil ke database: " + conn.getCatalog());
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }
    }
}