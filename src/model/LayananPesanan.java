package model;

import dao.UserDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LayananPesanan {
    private UserDAO userDAO = new UserDAO();
    private List<Menu> daftarMenu = new ArrayList<>();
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

    public void tambahMenu(Menu m) {
        daftarMenu.add(m);
    }

    public List<Menu> getDaftarMenu() {
        return daftarMenu;
    }

    public boolean updateStok(String namaMenu, int jumlah) {
        Menu m = cariMenu(namaMenu);
        if (m == null || jumlah <= 0) {
            return false;
        }
        m.tambahStok(jumlah);
        return true;
    }

    public boolean ubahHarga(String namaMenu, int hargaBaru) {
        Menu m = cariMenu(namaMenu);
        if (m == null || hargaBaru <= 0) {
            return false;
        }
        m.setHarga(hargaBaru);
        return true;
    }

    public boolean hapusMenu(String namaMenu) {
        Menu m = cariMenu(namaMenu);
        if (m == null) {
            return false;
        }
        daftarMenu.remove(m);
        return true;
    }

    private Menu cariMenu(String namaMenu) {
        for (Menu m : daftarMenu) {
            if (m.getNama().equalsIgnoreCase(namaMenu)) {
                return m;
            }
        }
        return null;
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

    public void tampilkanStok() {
        System.out.println("Stok menu dan toping:");
        for (Menu m : daftarMenu) {
            System.out.println("- " + m.getNama() + " (" + m.getKategori() + ") : "
                    + m.getStok() + " | Rp" + m.getHarga());
        }
    }
}