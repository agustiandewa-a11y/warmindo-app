package model;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Pesanan {
    private String idPesanan;
    private Date tanggal;
    private User user; 
    private List<ItemPesanan> daftarItem = new ArrayList<>();

    public Pesanan(String idPesanan, User user) {
        this.idPesanan = idPesanan;
        this.user = user;
        this.tanggal = new Date(); 
    }

    public void tambahItem(ItemPesanan item) {
        daftarItem.add(item);
    }

    
    public void hapusItem(ItemPesanan item) {
        daftarItem.remove(item);
    }

    public int hitungTotal() {
        int total = 0;
        for (ItemPesanan item : daftarItem) {
            total = total + item.hitungSubtotal();
        }
        return total;
    }

    public String getIdPesanan() {
        return idPesanan;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public User getUser() {
        return user;
    }

    public List<ItemPesanan> getDaftarItem() {
        return daftarItem;
    }
}
