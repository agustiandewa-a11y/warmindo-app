package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.ItemPesanan;
import model.Menu;

public abstract class BaseFrame extends JFrame {
    protected static final Color MERAH = new Color(227, 30, 36);
    protected static final Color KUNING = new Color(255, 230, 0);
    protected static final Color KUNING_MUDA = new Color(255, 246, 179);
    protected static final Color HIJAU = new Color(27, 163, 74);
    protected static final Color KREM = new Color(255, 253, 245);

    private String judul;

    public BaseFrame(String judul) {
        super("Warmindo - " + judul);
        this.judul = judul;
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    protected abstract JPanel buatIsi();

    public void tampilkan() {
        JPanel isi = buatIsi();
        isi.setBackground(KREM);
        setLayout(new BorderLayout());
        add(buatKepala(), BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel buatKepala() {
        JLabel namaAplikasi = new JLabel("Sistem Pesanan dan Stok Warmindo");
        namaAplikasi.setFont(new Font("Segoe UI", Font.BOLD, 16));
        namaAplikasi.setForeground(KUNING);

        JLabel namaLayar = new JLabel("- " + judul);
        namaLayar.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        namaLayar.setForeground(KUNING_MUDA);

        JPanel merah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        merah.setBackground(MERAH);
        merah.add(namaAplikasi);
        merah.add(namaLayar);

        JPanel garis = new JPanel(new GridLayout(2, 1));
        garis.setPreferredSize(new Dimension(0, 10));
        garis.add(buatGaris(KUNING));
        garis.add(buatGaris(HIJAU));

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.add(merah, BorderLayout.CENTER);
        kepala.add(garis, BorderLayout.SOUTH);
        return kepala;
    }

    private JPanel buatGaris(Color warna) {
        JPanel garis = new JPanel();
        garis.setBackground(warna);
        return garis;
    }

    protected JButton tombolUtama(String teks) {
        return buatTombol(teks, MERAH, Color.WHITE);
    }

    protected JButton tombolBiasa(String teks) {
        return buatTombol(teks, Color.WHITE, MERAH);
    }

    private JButton buatTombol(String teks, Color latar, Color warnaTeks) {
        JButton tombol = new JButton(teks);
        tombol.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tombol.setBackground(latar);
        tombol.setForeground(warnaTeks);
        tombol.setFocusPainted(false);
        tombol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MERAH),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        return tombol;
    }

    protected JTable buatTabel(String... kolom) {
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabel.setRowHeight(30);
        tabel.setSelectionBackground(KUNING_MUDA);
        tabel.setSelectionForeground(Color.BLACK);
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabel.getTableHeader().setBackground(KUNING_MUDA);
        return tabel;
    }

    protected void isiTabelItem(JTable tabel, List<ItemPesanan> daftarItem) {
        DefaultTableModel model = (DefaultTableModel) tabel.getModel();
        model.setRowCount(0);
        for (ItemPesanan item : daftarItem) {
            String toping = "";
            for (Menu t : item.getDaftarToping()) {
                toping = toping.isEmpty() ? t.getNama() : toping + ", " + t.getNama();
            }
            model.addRow(new Object[] {
                item.getMenu().getNama(),
                item.getJumlah(),
                toping.isEmpty() ? "-" : toping,
                rupiah(item.hitungSubtotal())
            });
        }
    }

    protected String rupiah(int angka) {
        return "Rp " + String.format("%,d", angka).replace(',', '.');
    }

    protected void pindahKe(BaseFrame layarBaru) {
        dispose();
        layarBaru.tampilkan();
    }

    protected void tampilkanPeringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}