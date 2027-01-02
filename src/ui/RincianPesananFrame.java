package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.LayananPesanan;
import model.Pesanan;

public class RincianPesananFrame extends BaseFrame {
    private static final int BATAS_DAFTAR = 20;

    private LayananPesanan layanan;
    private List<Pesanan> daftarPesanan = new ArrayList<>();
    private JTable tabelPesanan = buatTabel("No.", "Total");
    private JTextField inputNomor = new JTextField();
    private JLabel labelJudul = new JLabel();
    private JLabel labelInfo = new JLabel();
    private JTable tabel = buatTabel("Menu", "Jumlah", "Toping", "Subtotal");
    private JLabel labelTotal = new JLabel();

    public RincianPesananFrame(LayananPesanan layanan) {
        super("Lihat Rincian Pesanan");
        this.layanan = layanan;
    }

    @Override
    protected JPanel buatIsi() {
        JButton tombolKembali = tombolBiasa("Kembali");
        tombolKembali.addActionListener(e -> pindahKe(new MenuUtamaFrame(layanan)));

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bawah.setOpaque(false);
        bawah.add(tombolKembali);

        JPanel isi = new JPanel(new BorderLayout(15, 15));
        isi.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));
        isi.add(buatPencarian(), BorderLayout.NORTH);
        isi.add(buatDaftarPesanan(), BorderLayout.WEST);
        isi.add(buatRincian(), BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        kosongkan();
        muatDaftarPesanan();
        return isi;
    }

    private JPanel buatPencarian() {
        inputNomor.setPreferredSize(new Dimension(220, 36));
        inputNomor.addActionListener(e -> cariPesanan());
        JButton tombolCari = tombolUtama("Cari");
        tombolCari.addActionListener(e -> cariPesanan());

        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        pencarian.setBackground(Color.WHITE);
        pencarian.add(new JLabel("No. Pesanan"));
        pencarian.add(inputNomor);
        pencarian.add(tombolCari);
        return pencarian;
    }

    private JPanel buatRincian() {
        labelJudul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        labelInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        labelTotal.setFont(new Font("Segoe UI", Font.BOLD, 24));
        labelTotal.setHorizontalAlignment(JLabel.RIGHT);

        JPanel atas = new JPanel(new GridLayout(2, 1, 0, 4));
        atas.setOpaque(false);
        atas.add(labelJudul);
        atas.add(labelInfo);

        JPanel rincian = new JPanel(new BorderLayout(0, 12));
        rincian.setBackground(Color.WHITE);
        rincian.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        rincian.add(atas, BorderLayout.NORTH);
        rincian.add(new JScrollPane(tabel), BorderLayout.CENTER);
        rincian.add(labelTotal, BorderLayout.SOUTH);
        return rincian;
    }

    private JPanel buatDaftarPesanan() {
        JLabel judulDaftar = new JLabel("Daftar Pesanan");
        judulDaftar.setFont(new Font("Segoe UI", Font.BOLD, 20));
        tabelPesanan.getSelectionModel().addListSelectionListener(e -> pilihPesanan());

        JPanel daftar = new JPanel(new BorderLayout(0, 12));
        daftar.setPreferredSize(new Dimension(250, 0));
        daftar.setBackground(Color.WHITE);
        daftar.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        daftar.add(judulDaftar, BorderLayout.NORTH);
        daftar.add(new JScrollPane(tabelPesanan), BorderLayout.CENTER);
        return daftar;
    }

    private void muatDaftarPesanan() {
        try {
            String nomorBaru = layanan.buatPesananBaru().getIdPesanan();
            int nomor = Integer.parseInt(nomorBaru.substring(1)) - 1;
            while (nomor >= 1 && daftarPesanan.size() < BATAS_DAFTAR) {
                tambahKeDaftar("P" + nomor);
                nomor--;
            }
        } catch (SQLException e) {
            tampilkanPeringatan("Pesanan gagal dimuat. Pastikan MySQL sudah menyala.");
        }
        if (!daftarPesanan.isEmpty()) {
            tabelPesanan.setRowSelectionInterval(0, 0);
        }
    }

    private void tambahKeDaftar(String idPesanan) throws SQLException {
        try {
            Pesanan p = layanan.tampilkanPesanan(idPesanan);
            daftarPesanan.add(p);
            DefaultTableModel model = (DefaultTableModel) tabelPesanan.getModel();
            model.addRow(new Object[] {p.getIdPesanan(), rupiah(p.hitungTotal())});
        } catch (IllegalArgumentException e) {
            // nomor pesanan yang sudah dihapus dilewati
        }
    }

    private void pilihPesanan() {
        int baris = tabelPesanan.getSelectedRow();
        if (baris != -1) {
            tampilkanRincian(daftarPesanan.get(baris));
        }
    }

    private void cariPesanan() {
        tabelPesanan.clearSelection();
        try {
            tampilkanRincian(layanan.tampilkanPesanan(inputNomor.getText().trim()));
        } catch (IllegalArgumentException e) {
            kosongkan();
            tampilkanPeringatan(e.getMessage());
        } catch (SQLException e) {
            kosongkan();
            tampilkanPeringatan("Pesanan gagal dimuat. Pastikan MySQL sudah menyala.");
        }
    }

    private void tampilkanRincian(Pesanan p) {
        labelJudul.setText("Rincian Pesanan " + p.getIdPesanan());
        labelInfo.setText("Tanggal: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(p.getTanggal())
                + "     Dicatat oleh: " + p.getUser().getNama());
        isiTabelItem(tabel, p.getDaftarItem());
        labelTotal.setText("Total  " + rupiah(p.hitungTotal()));
    }

    private void kosongkan() {
        labelJudul.setText("Rincian Pesanan");
        labelInfo.setText("Pilih pesanan di daftar atau cari lewat nomor pesanan.");
        isiTabelItem(tabel, new ArrayList<>());
        labelTotal.setText("Total  " + rupiah(0));
    }
}