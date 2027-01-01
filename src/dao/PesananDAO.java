package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Map;
import model.ItemPesanan;
import model.Menu;
import model.Pesanan;
import model.User;

public class PesananDAO {
    private UserDAO userDAO = new UserDAO();

    public void simpan(Pesanan p, Map<String, Integer> kebutuhan) throws SQLException {
        try (Connection conn = Koneksi.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                simpanDataPesanan(conn, p);
                kurangiStok(conn, kebutuhan);
                for (ItemPesanan item : p.getDaftarItem()) {
                    int idItem = simpanItem(conn, p.getIdPesanan(), item);
                    simpanToping(conn, idItem, item);
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public String nomorBerikutnya() throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_pesanan, 2) AS UNSIGNED)) FROM pesanan "
                + "WHERE id_pesanan REGEXP '^P[0-9]+$'";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return "P" + (rs.getInt(1) + 1);
        }
    }

    public Pesanan cari(String idPesanan) throws SQLException {
        String sql = "SELECT * FROM pesanan WHERE id_pesanan = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                User user = userDAO.cariUsername(rs.getString("username"));
                Pesanan p = new Pesanan(
                        rs.getString("id_pesanan"), user, rs.getTimestamp("tanggal"));
                ambilItem(conn, p);
                return p;
            }
        }
    }

    private void simpanDataPesanan(Connection conn, Pesanan p) throws SQLException {
        String sql = "INSERT INTO pesanan (id_pesanan, tanggal, username) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getIdPesanan());
            ps.setTimestamp(2, new Timestamp(p.getTanggal().getTime()));
            ps.setString(3, p.getUser().getUsername());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Nomor pesanan " + p.getIdPesanan() + " sudah dipakai.");
        }
    }

    private void kurangiStok(Connection conn, Map<String, Integer> kebutuhan) throws SQLException {
        String sql = "UPDATE menu SET stok = stok - ? WHERE nama = ? AND stok >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Map.Entry<String, Integer> e : kebutuhan.entrySet()) {
                ps.setInt(1, e.getValue());
                ps.setString(2, e.getKey());
                ps.setInt(3, e.getValue());
                if (ps.executeUpdate() == 0) {
                    throw new IllegalStateException("Stok " + e.getKey() + " tidak cukup.");
                }
            }
        }
    }

    private int simpanItem(Connection conn, String idPesanan, ItemPesanan item) throws SQLException {
        String sql = "INSERT INTO item_pesanan (id_pesanan, nama_menu, jumlah, harga) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, idPesanan);
            ps.setString(2, item.getMenu().getNama());
            ps.setInt(3, item.getJumlah());
            ps.setInt(4, item.getHarga());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void simpanToping(Connection conn, int idItem, ItemPesanan item) throws SQLException {
        String sql = "INSERT INTO item_toping (id_item, nama_menu, harga) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Menu toping : item.getDaftarToping()) {
                ps.setInt(1, idItem);
                ps.setString(2, toping.getNama());
                ps.setInt(3, toping.getHarga());
                ps.executeUpdate();
            }
        }
    }

    private void ambilItem(Connection conn, Pesanan p) throws SQLException {
        String sql = "SELECT i.id_item, i.jumlah, i.harga AS harga_pesan, m.* "
                + "FROM item_pesanan i JOIN menu m ON m.nama = i.nama_menu "
                + "WHERE i.id_pesanan = ? ORDER BY i.id_item";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getIdPesanan());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Menu menu = new Menu(rs.getString("nama"), rs.getString("kategori"),
                            rs.getInt("harga"), rs.getInt("stok"));
                    ItemPesanan item = new ItemPesanan(
                            menu, rs.getInt("jumlah"), rs.getInt("harga_pesan"));
                    ambilToping(conn, rs.getInt("id_item"), item);
                    p.tambahItem(item);
                }
            }
        }
    }

    private void ambilToping(Connection conn, int idItem, ItemPesanan item) throws SQLException {
        String sql = "SELECT t.harga AS harga_pesan, m.nama, m.kategori, m.stok "
                + "FROM item_toping t JOIN menu m ON m.nama = t.nama_menu "
                + "WHERE t.id_item = ? ORDER BY m.nama";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idItem);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    item.tambahToping(new Menu(rs.getString("nama"), rs.getString("kategori"),
                            rs.getInt("harga_pesan"), rs.getInt("stok")));
                }
            }
        }
    }
}