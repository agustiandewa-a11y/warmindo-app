package model;

import dao.MenuDAO;
import dao.UserDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LayananPesanan {
    private UserDAO userDAO = new UserDAO();
    private MenuDAO menuDAO = new MenuDAO();
    private List<Pesanan> daftarPesanan = new ArrayList<>();
    private User userAktif;

    public LayananPesanan() {
    }

    public User login(String username, String password) throws SQLException {
        User user = userDAO.cariUsername(username);
        if (user == null || !user.cekPassword(password)) {
            throw new IllegalArgumentException("Username atau password salah. Silakan coba lagi.");
        }
        userAktif = user;
        return user;
    }

    public void logout() {
        userAktif = null;
    }

    public User getUserAktif() {
        return userAktif;
    }

    public List<User> getDaftarKaryawan() throws SQLException {
        pastikanOwner();
        return userDAO.ambilKaryawan();
    }

    public void tambahKaryawan(String nama, String username, String password) throws SQLException {
        pastikanOwner();
        if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Nama, username, dan password wajib diisi.");
        }
        if (nama.length() > 32 || username.length() > 50) {
            throw new IllegalArgumentException("Nama maksimal 32 huruf dan username maksimal 50 huruf.");
        }
        userDAO.tambahKaryawan(nama, username, password);
    }

    public void hapusKaryawan(String username) throws SQLException {
        pastikanOwner();
        userDAO.hapusKaryawan(username);
    }

    private void pastikanOwner() {
        if (userAktif == null || !userAktif.bisaKelolaMenu()) {
            throw new IllegalStateException("Fitur ini hanya untuk owner.");
        }
    }

    public List<Menu> getDaftarMenu() throws SQLException {
        return menuDAO.ambilSemua();
    }

    public void tambahMenu(Menu m) throws SQLException {
        pastikanOwner();
        if (m.getNama().length() > 100) {
            throw new IllegalArgumentException("Nama menu maksimal 100 huruf.");
        }
        menuDAO.tambah(m);
    }

    public void updateStok(String namaMenu, int jumlah) throws SQLException {
        pastikanOwner();
        Menu m = cariMenu(namaMenu);
        m.tambahStok(jumlah);
        menuDAO.tambahStok(m.getNama(), jumlah);
    }

    public void ubahHarga(String namaMenu, int hargaBaru) throws SQLException {
        pastikanOwner();
        Menu m = cariMenu(namaMenu);
        m.setHarga(hargaBaru);
        menuDAO.ubahHarga(m.getNama(), hargaBaru);
    }

    public void hapusMenu(String namaMenu) throws SQLException {
        pastikanOwner();
        Menu m = cariMenu(namaMenu);
        menuDAO.hapus(m.getNama());
    }

    private Menu cariMenu(String namaMenu) throws SQLException {
        for (Menu m : menuDAO.ambilSemua()) {
            if (m.getNama().equalsIgnoreCase(namaMenu)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Menu " + namaMenu + " tidak ditemukan.");
    }

    public List<Menu> tampilkanStok() throws SQLException {
        pastikanOwner();
        return menuDAO.ambilSemua();
    }

    public boolean simpanPesanan(Pesanan p) {
        if (p.getDaftarItem().isEmpty()) {
            return false;
        }

        Map<Menu, Integer> kebutuhan = new HashMap<>();
        for (ItemPesanan item : p.getDaftarItem()) {
            tambahKebutuhan(kebutuhan, item.getMenu(), item.getJumlah());
            for (Menu t : item.getDaftarToping()) {
                tambahKebutuhan(kebutuhan, t, item.getJumlah());
            }
        }

        for (Map.Entry<Menu, Integer> e : kebutuhan.entrySet()) {
            if (e.getValue() > e.getKey().getStok()) {
                return false;
            }
        }

        for (Map.Entry<Menu, Integer> e : kebutuhan.entrySet()) {
            e.getKey().kurangiStok(e.getValue());
        }
        daftarPesanan.add(p);
        return true;
    }

    private void tambahKebutuhan(Map<Menu, Integer> kebutuhan, Menu m, int jumlah) {
        kebutuhan.put(m, kebutuhan.getOrDefault(m, 0) + jumlah);
    }

    public Pesanan tampilkanPesanan(String idPesanan) {
        for (Pesanan p : daftarPesanan) {
            if (p.getIdPesanan().equalsIgnoreCase(idPesanan)) {
                return p;
            }
        }
        return null;
    }
}