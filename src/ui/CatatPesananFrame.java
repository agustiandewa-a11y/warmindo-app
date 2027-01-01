package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import model.ItemPesanan;
import model.LayananPesanan;
import model.Menu;
import model.Pesanan;

public class CatatPesananFrame extends BaseFrame {
    private LayananPesanan layanan;
    private Pesanan pesanan;
    private List<Menu> daftarMenu = new ArrayList<>();
    private List<Menu> daftarToping = new ArrayList<>();
    private List<JCheckBox> pilihanToping = new ArrayList<>();
    private JLabel info = new JLabel();
    private JComboBox<String> pilihMenu = new JComboBox<>();
    private JTextField inputJumlah = new JTextField("1");
    private JPanel panelToping = new JPanel(new GridLayout(0, 1, 0, 4));
    private JTable tabel = buatTabel("Menu", "Jumlah", "Toping", "Subtotal");
    private JLabel labelTotal = new JLabel("Rp 0");

    public CatatPesananFrame(LayananPesanan layanan) {
        super("Catat Pesanan");
        this.layanan = layanan;
    }

    @Override
    protected JPanel buatIsi() {
        info.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JPanel isi = new JPanel(new BorderLayout(20, 15));
        isi.setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));
        isi.add(info, BorderLayout.NORTH);
        isi.add(buatFormItem(), BorderLayout.WEST);
        isi.add(buatIsiPesanan(), BorderLayout.CENTER);
        muatData();
        return isi;
    }

    private JPanel buatFormItem() {
        JButton tombolKurang = tombolBiasa("-");
        tombolKurang.addActionListener(e -> ubahJumlah(-1));
        JButton tombolLebih = tombolBiasa("+");
        tombolLebih.addActionListener(e -> ubahJumlah(1));

        JPanel barisJumlah = new JPanel(new BorderLayout(6, 0));
        barisJumlah.setOpaque(false);
        barisJumlah.add(tombolKurang, BorderLayout.WEST);
        barisJumlah.add(inputJumlah, BorderLayout.CENTER);
        barisJumlah.add(tombolLebih, BorderLayout.EAST);

        JPanel atas = new JPanel(new GridLayout(5, 1, 0, 6));
        atas.setOpaque(false);
        atas.add(new JLabel("Menu"));
        atas.add(pilihMenu);
        atas.add(new JLabel("Jumlah"));
        atas.add(barisJumlah);
        atas.add(new JLabel("Toping (boleh lebih dari satu)"));

        panelToping.setBackground(Color.WHITE);
        JPanel bungkusToping = new JPanel(new BorderLayout());
        bungkusToping.setBackground(Color.WHITE);
        bungkusToping.add(panelToping, BorderLayout.NORTH);

        JButton tombolTambah = tombolBiasa("Tambah ke Pesanan");
        tombolTambah.addActionListener(e -> tambahItem());

        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));
        form.setPreferredSize(new Dimension(290, 0));
        form.add(atas, BorderLayout.NORTH);
        form.add(new JScrollPane(bungkusToping), BorderLayout.CENTER);
        form.add(tombolTambah, BorderLayout.SOUTH);
        return form;
    }

    private JPanel buatIsiPesanan() {
        labelTotal.setFont(new Font("Segoe UI", Font.BOLD, 26));
        JLabel tulisanTotal = new JLabel("Total");
        tulisanTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JPanel barisTotal = new JPanel(new BorderLayout());
        barisTotal.setOpaque(false);
        barisTotal.add(tulisanTotal, BorderLayout.WEST);
        barisTotal.add(labelTotal, BorderLayout.EAST);

        JButton tombolHapus = tombolBiasa("Hapus Item");
        tombolHapus.addActionListener(e -> hapusItem());
        JButton tombolSimpan = tombolUtama("Simpan Pesanan");
        tombolSimpan.addActionListener(e -> simpanPesanan());
        JButton tombolKembali = tombolBiasa("Kembali");
        tombolKembali.addActionListener(e -> kembali());

        JPanel barisTombol = new JPanel(new GridLayout(1, 3, 10, 0));
        barisTombol.setOpaque(false);
        barisTombol.add(tombolSimpan);
        barisTombol.add(tombolHapus);
        barisTombol.add(tombolKembali);

        JPanel bawah = new JPanel(new BorderLayout(0, 12));
        bawah.setOpaque(false);
        bawah.add(barisTotal, BorderLayout.NORTH);
        bawah.add(barisTombol, BorderLayout.SOUTH);

        JPanel kanan = new JPanel(new BorderLayout(0, 12));
        kanan.setBackground(Color.WHITE);
        kanan.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        kanan.add(new JScrollPane(tabel), BorderLayout.CENTER);
        kanan.add(bawah, BorderLayout.SOUTH);
        return kanan;
    }

    private void muatData() {
        try {
            pesanan = layanan.buatPesananBaru();
            info.setText("No. Pesanan: " + pesanan.getIdPesanan()
                    + "     Tanggal: " + new SimpleDateFormat("dd/MM/yyyy").format(pesanan.getTanggal())
                    + "     Dicatat oleh: " + pesanan.getUser().getNama());
            for (Menu m : layanan.getDaftarMenu()) {
                if (m.getKategori().equals("toping")) {
                    JCheckBox kotak = new JCheckBox(m.getNama() + " (" + rupiah(m.getHarga()) + ")");
                    kotak.setBackground(Color.WHITE);
                    daftarToping.add(m);
                    pilihanToping.add(kotak);
                    panelToping.add(kotak);
                } else {
                    daftarMenu.add(m);
                    pilihMenu.addItem(m.getNama() + " (" + rupiah(m.getHarga()) + ")");
                }
            }
        } catch (SQLException e) {
            tampilkanPeringatan("Data menu gagal dimuat. Pastikan MySQL sudah menyala.");
        }
    }

    private void tambahItem() {
        try {
            pastikanSiap();
            if (pilihMenu.getSelectedIndex() < 0) {
                throw new IllegalArgumentException("Belum ada menu yang dipilih.");
            }
            ItemPesanan item = new ItemPesanan(
                    daftarMenu.get(pilihMenu.getSelectedIndex()), bacaJumlah());
            for (int i = 0; i < pilihanToping.size(); i++) {
                if (pilihanToping.get(i).isSelected()) {
                    item.tambahToping(daftarToping.get(i));
                }
            }
            pesanan.tambahItem(item);
            kosongkanForm();
            tampilkanItem();
        } catch (IllegalArgumentException | IllegalStateException e) {
            tampilkanPeringatan(e.getMessage());
        }
    }

    private void hapusItem() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            tampilkanPeringatan("Pilih dulu item di tabel yang mau dihapus.");
            return;
        }
        pesanan.hapusItem(pesanan.getDaftarItem().get(baris));
        tampilkanItem();
    }

    private void simpanPesanan() {
        try {
            pastikanSiap();
            layanan.simpanPesanan(pesanan);
            JOptionPane.showMessageDialog(this, "Pesanan " + pesanan.getIdPesanan()
                    + " berhasil disimpan. Total " + rupiah(pesanan.hitungTotal()) + ".");
            pindahKe(new CatatPesananFrame(layanan));
        } catch (IllegalArgumentException | IllegalStateException e) {
            tampilkanPeringatan(e.getMessage());
        } catch (SQLException e) {
            tampilkanPeringatan("Pesanan gagal disimpan. Pastikan MySQL sudah menyala.");
        }
    }

    private void kembali() {
        if (pesanan != null && !pesanan.getDaftarItem().isEmpty()) {
            int jawaban = JOptionPane.showConfirmDialog(this,
                    "Pesanan ini belum disimpan. Tetap kembali?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawaban != JOptionPane.YES_OPTION) {
                return;
            }
        }
        pindahKe(new MenuUtamaFrame(layanan));
    }

    private void pastikanSiap() {
        if (pesanan == null) {
            throw new IllegalStateException("Data belum dimuat. Nyalakan MySQL, lalu buka lagi layar ini.");
        }
    }

    private void tampilkanItem() {
        isiTabelItem(tabel, pesanan.getDaftarItem());
        labelTotal.setText(rupiah(pesanan.hitungTotal()));
    }

    private void kosongkanForm() {
        inputJumlah.setText("1");
        for (JCheckBox kotak : pilihanToping) {
            kotak.setSelected(false);
        }
    }

    private void ubahJumlah(int selisih) {
        try {
            int jumlah = bacaJumlah() + selisih;
            if (jumlah >= 1) {
                inputJumlah.setText(String.valueOf(jumlah));
            }
        } catch (IllegalArgumentException e) {
            inputJumlah.setText("1");
        }
    }

    private int bacaJumlah() {
        try {
            return Integer.parseInt(inputJumlah.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Jumlah harus berupa angka.");
        }
    }
}