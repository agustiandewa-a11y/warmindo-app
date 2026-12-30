package model;

import java.util.ArrayList;
import java.util.List;

public class ItemPesanan {
    private Menu menu;
    private int jumlah;
    private int harga;
    private List<Menu> daftarToping = new ArrayList<>();

    public ItemPesanan(Menu menu, int jumlah) {
        this(menu, jumlah, menu.getHarga());
    }

    public ItemPesanan(Menu menu, int jumlah, int harga) {
        if (jumlah < 1) {
            throw new IllegalArgumentException("Jumlah pesanan minimal 1.");
        }
        this.menu = menu;
        this.jumlah = jumlah;
        this.harga = harga;
    }

    public void tambahToping(Menu t) {
        for (Menu toping : daftarToping) {
            if (toping.getNama().equalsIgnoreCase(t.getNama())) {
                throw new IllegalArgumentException("Toping " + t.getNama() + " sudah dipilih.");
            }
        }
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

    public int getHarga() {
        return harga;
    }

    public List<Menu> getDaftarToping() {
        return daftarToping;
    }
}