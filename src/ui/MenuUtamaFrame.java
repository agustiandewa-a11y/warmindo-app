package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.LayananPesanan;
import model.User;

public class MenuUtamaFrame extends BaseFrame {
    private LayananPesanan layanan;

    public MenuUtamaFrame(LayananPesanan layanan) {
        super("Menu Utama");
        this.layanan = layanan;
    }

    @Override
    protected JPanel buatIsi() {
        JPanel isi = new JPanel(new BorderLayout(0, 25));
        isi.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        isi.add(buatSambutan(), BorderLayout.NORTH);

        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setOpaque(false);
        bungkus.add(buatDaftarTombol(), BorderLayout.NORTH);
        isi.add(bungkus, BorderLayout.CENTER);
        return isi;
    }

    private JPanel buatSambutan() {
        User user = layanan.getUserAktif();

        JLabel sapaan = new JLabel("Selamat datang, " + user.getNama());
        sapaan.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel role = new JLabel("Role: " + user.getRole());
        role.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        teks.add(sapaan);
        teks.add(role);

        JButton tombolLogout = tombolBiasa("Logout");
        tombolLogout.addActionListener(e -> prosesLogout());

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(teks, BorderLayout.WEST);
        atas.add(tombolLogout, BorderLayout.EAST);
        return atas;
    }

    private JPanel buatDaftarTombol() {
        JPanel daftar = new JPanel(new GridLayout(0, 2, 20, 20));
        daftar.setBackground(Color.WHITE);
        daftar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KUNING, 2),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)));

        daftar.add(buatTombolMenu("Catat Pesanan"));
        daftar.add(buatTombolMenu("Lihat Rincian Pesanan"));

        if (layanan.getUserAktif().bisaKelolaMenu()) {
            daftar.add(buatTombolMenu("Kelola Menu dan Toping"));
            daftar.add(buatTombolMenu("Lihat Stok"));
            daftar.add(buatTombolMenu("Kelola Akun Karyawan"));
        }
        return daftar;
    }

    private JButton buatTombolMenu(String teks) {
        JButton tombol = tombolBiasa(teks);
        tombol.setBackground(KUNING_MUDA);
        tombol.addActionListener(e -> bukaLayar(teks));
        return tombol;
    }

    private void bukaLayar(String nama) {
        switch (nama) {
            case "Catat Pesanan":
                pindahKe(new CatatPesananFrame(layanan));
                break;
            case "Lihat Rincian Pesanan":
                pindahKe(new RincianPesananFrame(layanan));
                break;
            case "Kelola Menu dan Toping":
                pindahKe(new KelolaMenuFrame(layanan));
                break;
            case "Lihat Stok":
                pindahKe(new LihatStokFrame(layanan));
                break;
            case "Kelola Akun Karyawan":
                pindahKe(new KelolaAkunFrame(layanan));
                break;
            default:
                tampilkanPeringatan("Layar " + nama + " tidak ditemukan.");
        }
    }

    private void prosesLogout() {
        layanan.logout();
        pindahKe(new LoginFrame(layanan));
    }
}