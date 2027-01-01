package model;

import dao.MenuDAO;
import dao.PesananDAO;
import dao.UserDAO;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LayananPesanan {
    private UserDAO userDAO = new UserDAO();
    private MenuDAO menuDAO = new MenuDAO();
    private PesananDAO pesananDAO = new PesananDAO();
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

    public Pesanan buatPesananBaru() throws SQLException {
        return new Pesanan(pesananDAO.nomorBerikutnya(), userAktif);
    }

    public void simpanPesanan(Pesanan p) throws SQLException {
        if (p.getDaftarItem().isEmpty()) {
            throw new IllegalArgumentException("Pesanan masih kosong. Tambahkan minimal satu menu.");
        }

        Map<String, Integer> kebutuhan = hitungKebutuhan(p);
        for (Map.Entry<String, Integer> e : kebutuhan.entrySet()) {
            cariMenu(e.getKey()).kurangiStok(e.getValue());
        }
        pesananDAO.simpan(p, kebutuhan);
    }

    private Map<String, Integer> hitungKebutuhan(Pesanan p) {
        Map<String, Integer> kebutuhan = new HashMap<>();
        for (ItemPesanan item : p.getDaftarItem()) {
            kebutuhan.merge(item.getMenu().getNama(), item.getJumlah(), Integer::sum);
            for (Menu toping : item.getDaftarToping()) {
                kebutuhan.merge(toping.getNama(), item.getJumlah(), Integer::sum);
            }
        }
        return kebutuhan;
    }

    public Pesanan tampilkanPesanan(String idPesanan) throws SQLException {
        if (idPesanan.isEmpty()) {
            throw new IllegalArgumentException("Nomor pesanan wajib diisi.");
        }
        Pesanan p = pesananDAO.cari(idPesanan);
        if (p == null) {
            throw new IllegalArgumentException("Pesanan " + idPesanan + " tidak ditemukan.");
        }
        return p;
    }
}