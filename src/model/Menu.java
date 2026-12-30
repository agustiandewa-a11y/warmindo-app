package model;

public class Menu {
    private String nama;
    private String kategori;
    private int harga;
    private int stok;

    public Menu(String nama, String kategori, int harga, int stok) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama menu wajib diisi.");
        }
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        }
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh minus.");
        }
        this.nama = nama.trim();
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
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        }
        this.harga = harga;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah stok yang ditambah harus lebih dari 0.");
        }
        stok = stok + jumlah;
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah stok yang dikurangi harus lebih dari 0.");
        }
        if (jumlah > stok) {
            throw new IllegalStateException("Stok " + nama + " tidak cukup. Sisa stok: " + stok + ".");
        }
        stok = stok - jumlah;
    }
}