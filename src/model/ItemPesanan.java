package model;
import java.util.ArrayList;
import java.util.List;

public class ItemPesanan {
    private Menu menu;
    private int jumlah;
    private int harga; 
    private List<Menu> daftarToping = new ArrayList<>();

    public ItemPesanan(Menu menu, int jumlah) {
        this.menu = menu;
        this.jumlah = jumlah;
        this.harga = menu.getHarga();
    }

    
    public void tambahToping(Menu t) {
        daftarToping.add(t);
    }

    
    public int hitungSubtotal() {
        int hargaToping = 0;
        for (Menu t : daftarToping) {
            hargaToping = hargaToping + t.getHarga();
        }
        return jumlah * (harga + hargaToping);
    }

    public Menu getMenu() {
        return menu;
    }

    public int getJumlah() {
        return jumlah;
    }

    public List<Menu> getDaftarToping() {
        return daftarToping;
    }
}
