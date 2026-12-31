package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import model.Menu;

public class MenuDAO {

    public List<Menu> ambilSemua() throws SQLException {
        String sql = "SELECT * FROM menu ORDER BY kategori, nama";
        List<Menu> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Menu(
                        rs.getString("nama"),
                        rs.getString("kategori"),
                        rs.getInt("harga"),
                        rs.getInt("stok")));
            }
        }
        return daftar;
    }

    public void tambah(Menu m) throws SQLException {
        String sql = "INSERT INTO menu (nama, kategori, harga, stok) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNama());
            ps.setString(2, m.getKategori());
            ps.setInt(3, m.getHarga());
            ps.setInt(4, m.getStok());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Menu " + m.getNama() + " sudah ada.");
        }
    }

    public void tambahStok(String nama, int jumlah) throws SQLException {
        String sql = "UPDATE menu SET stok = stok + ? WHERE nama = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setString(2, nama);
            ps.executeUpdate();
        }
    }

    public void ubahHarga(String nama, int harga) throws SQLException {
        String sql = "UPDATE menu SET harga = ? WHERE nama = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, harga);
            ps.setString(2, nama);
            ps.executeUpdate();
        }
    }

    public void hapus(String nama) throws SQLException {
        String sql = "DELETE FROM menu WHERE nama = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Menu " + nama + " sudah pernah dipesan dan tidak bisa dihapus.");
        }
    }
}
