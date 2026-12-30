package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import model.Karyawan;
import model.Owner;
import model.User;

public class UserDAO {

    public User cariUsername(String username) throws SQLException {
        String sql = "SELECT * FROM user WHERE username = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return buatUser(rs);
                }
                return null;
            }
        }
    }

    public List<User> ambilKaryawan() throws SQLException {
        String sql = "SELECT * FROM user WHERE role = 'karyawan' ORDER BY nama";
        List<User> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(buatUser(rs));
            }
        }
        return daftar;
    }

    public void tambahKaryawan(String nama, String username, String password) throws SQLException {
        String sql = "INSERT INTO user (username, nama, password, role) VALUES (?, ?, ?, 'karyawan')";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, nama);
            ps.setString(3, User.hashPassword(password));
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Username sudah dipakai");
        }
    }

    public void hapusKaryawan(String username) throws SQLException {
        String sql = "DELETE FROM user WHERE username = ? AND role = 'karyawan'";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Akun karyawan tidak ditemukan");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Karyawan sudah pernah mencatat pesanan, akun tidak bisa dihapus");
        }
    }

    private User buatUser(ResultSet rs) throws SQLException {
        String nama = rs.getString("nama");
        String username = rs.getString("username");
        String password = rs.getString("password");
        if (rs.getString("role").equals("owner")) {
            return new Owner(nama, username, password);
        }
        return new Karyawan(nama, username, password);
    }
}