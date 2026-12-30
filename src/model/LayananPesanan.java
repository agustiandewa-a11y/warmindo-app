package model;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LayananPesanan {
    private List<User> daftarUser = new ArrayList<>();
    private List<Menu> daftarMenu = new ArrayList<>();
    private List<Pesanan> daftarPesanan = new ArrayList<>();
    private User userAktif; 

    
    public LayananPesanan() {
        daftarUser.add(new Owner("Wili", "wili01", User.hashPassword("123")));
        daftarUser.add(new Karyawan("Kevin", "kevin02", User.hashPassword("456")));
    }

    
    public User login(String username, String password) {
        for (User u : daftarUser) {
            if (u.getUsername().equals(username) && u.cekPassword(password)) {
                userAktif = u;
                return u;
            }
        }
        return null;
    }

    public void logout() {
        userAktif = null;
    }

    public User getUserAktif() {
        return userAktif;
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
