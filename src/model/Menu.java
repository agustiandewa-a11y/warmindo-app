package model;
public class Menu {
    private String nama;
    private String kategori; 
    private int harga;
    private int stok;

    
    public Menu(String nama, String kategori, int harga, int stok) {
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = stok;
    }

    
    public Menu(String nama, String kategori, int harga) {
        this(nama, kategori, harga, 0);
    }

    public String getNama() {
        return nama;
    }

    public String getKategori() {
        return kategori;
    }

    public int getHarga() {
        return harga;
    }

    public int getStok() {
        return stok;
    }

    
    public void setHarga(int harga) {
        this.harga = harga;
    }

    
    public void tambahStok(int jumlah) {
        stok = stok + jumlah;
    }

    
    public void kurangiStok(int jumlah) {
        stok = stok - jumlah;
    }
}
