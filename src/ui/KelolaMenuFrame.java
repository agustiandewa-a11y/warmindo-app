package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.LayananPesanan;
import model.Menu;

public class KelolaMenuFrame extends BaseFrame {
    private LayananPesanan layanan;
    private JTextField inputNama = new JTextField();
    private JComboBox<String> pilihKategori =
            new JComboBox<>(new String[] {"makanan", "minuman", "toping"});
    private JTextField inputHarga = new JTextField();
    private JTextField inputStok = new JTextField();
    private JComboBox<String> pilihMenu = new JComboBox<>();
    private JTextField inputTambahStok = new JTextField();
    private JTextField inputHargaBaru = new JTextField();
    private JTable tabel = buatTabel("Nama", "Kategori", "Harga", "Stok");

    public KelolaMenuFrame(LayananPesanan layanan) {
        super("Kelola Menu dan Toping");
        this.layanan = layanan;
    }

    @Override
    protected JPanel buatIsi() {
        JPanel kanan = new JPanel(new BorderLayout(0, 15));
        kanan.setOpaque(false);
        kanan.add(new JScrollPane(tabel), BorderLayout.CENTER);
        kanan.add(buatFormUbah(), BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout(20, 0));
        isi.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        isi.add(buatFormTambah(), BorderLayout.WEST);
        isi.add(kanan, BorderLayout.CENTER);
        muatData();
        return isi;
    }

    private JPanel buatFormTambah() {
        JButton tombolSimpan = tombolUtama("Simpan Menu");
        tombolSimpan.addActionListener(e -> simpanMenu());

        JPanel form = new JPanel(new GridLayout(9, 1, 0, 6));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        form.add(new JLabel("Nama"));
        form.add(inputNama);
        form.add(new JLabel("Kategori"));
        form.add(pilihKategori);
        form.add(new JLabel("Harga"));
        form.add(inputHarga);
        form.add(new JLabel("Stok awal"));
        form.add(inputStok);
        form.add(tombolSimpan);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setOpaque(false);
        kiri.setPreferredSize(new Dimension(280, 0));
        kiri.add(form, BorderLayout.NORTH);
        return kiri;
    }

    private JPanel buatFormUbah() {
        JButton tombolHapus = tombolBiasa("Hapus Menu");
        tombolHapus.addActionListener(e -> hapusMenu());
        JButton tombolStok = tombolUtama("Tambah Stok");
        tombolStok.addActionListener(e -> tambahStok());
        JButton tombolHarga = tombolUtama("Ubah Harga");
        tombolHarga.addActionListener(e -> ubahHarga());
        JButton tombolKembali = tombolBiasa("Kembali");
        tombolKembali.addActionListener(e -> pindahKe(new MenuUtamaFrame(layanan)));

        JPanel form = new JPanel(new GridLayout(4, 3, 10, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        form.add(new JLabel("Pilih menu"));
        form.add(pilihMenu);
        form.add(tombolHapus);
        form.add(new JLabel("Tambah stok"));
        form.add(inputTambahStok);
        form.add(tombolStok);
        form.add(new JLabel("Harga baru"));
        form.add(inputHargaBaru);
        form.add(tombolHarga);
        form.add(new JLabel());
        form.add(new JLabel());
        form.add(tombolKembali);
        return form;
    }

    private void muatData() {
        DefaultTableModel model = (DefaultTableModel) tabel.getModel();
        Object terpilih = pilihMenu.getSelectedItem();
        model.setRowCount(0);
        pilihMenu.removeAllItems();
        try {
            for (Menu m : layanan.getDaftarMenu()) {
                model.addRow(new Object[] {
                    m.getNama(), m.getKategori(), rupiah(m.getHarga()), m.getStok()
                });
                pilihMenu.addItem(m.getNama());
            }
            if (terpilih != null) {
                pilihMenu.setSelectedItem(terpilih);
            }
        } catch (SQLException e) {
            tampilkanPeringatan("Data menu gagal dimuat. Pastikan MySQL sudah menyala.");
        }
    }

    private void simpanMenu() {
        try {
            Menu menu = new Menu(
                    inputNama.getText(),
                    pilihKategori.getSelectedItem().toString(),
                    bacaAngka(inputHarga, "Harga"),
                    bacaAngka(inputStok, "Stok awal"));
            layanan.tambahMenu(menu);
            inputNama.setText("");
            inputHarga.setText("");
            inputStok.setText("");
            selesai("Menu " + menu.getNama() + " berhasil ditambahkan.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            tampilkanPeringatan(e.getMessage());
        } catch (SQLException e) {
            tampilkanPeringatan("Menu gagal disimpan. Pastikan MySQL sudah menyala.");
        }
    }

    private void tambahStok() {
        try {
            String nama = namaTerpilih();
            layanan.updateStok(nama, bacaAngka(inputTambahStok, "Tambah stok"));
            inputTambahStok.setText("");
            selesai("Stok " + nama + " berhasil ditambah.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            tampilkanPeringatan(e.getMessage());
        } catch (SQLException e) {
            tampilkanPeringatan("Stok gagal disimpan. Pastikan MySQL sudah menyala.");
        }
    }

    private void ubahHarga() {
        try {
            String nama = namaTerpilih();
            layanan.ubahHarga(nama, bacaAngka(inputHargaBaru, "Harga baru"));
            inputHargaBaru.setText("");
            selesai("Harga " + nama + " berhasil diubah.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            tampilkanPeringatan(e.getMessage());
        } catch (SQLException e) {
            tampilkanPeringatan("Harga gagal disimpan. Pastikan MySQL sudah menyala.");
        }
    }

    private void hapusMenu() {
        try {
            String nama = namaTerpilih();
            int jawaban = JOptionPane.showConfirmDialog(this,
                    "Hapus menu " + nama + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawaban != JOptionPane.YES_OPTION) {
                return;
            }
            layanan.hapusMenu(nama);
            selesai("Menu " + nama + " berhasil dihapus.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            tampilkanPeringatan(e.getMessage());
        } catch (SQLException e) {
            tampilkanPeringatan("Menu gagal dihapus. Pastikan MySQL sudah menyala.");
        }
    }

    private String namaTerpilih() {
        if (pilihMenu.getSelectedItem() == null) {
            throw new IllegalArgumentException("Belum ada menu yang dipilih.");
        }
        return pilihMenu.getSelectedItem().toString();
    }

    private int bacaAngka(JTextField input, String namaKolom) {
        String teks = input.getText().trim();
        if (teks.isEmpty()) {
            throw new IllegalArgumentException(namaKolom + " wajib diisi.");
        }
        try {
            return Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaKolom + " harus berupa angka, tanpa titik atau huruf.");
        }
    }

    private void selesai(String pesan) {
        muatData();
        JOptionPane.showMessageDialog(this, pesan);
    }
}