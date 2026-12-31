package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.LayananPesanan;
import model.Menu;

public class LihatStokFrame extends BaseFrame {
    private LayananPesanan layanan;
    private JTable tabel = buatTabel("Nama", "Kategori", "Harga", "Stok");

    public LihatStokFrame(LayananPesanan layanan) {
        super("Lihat Stok");
        this.layanan = layanan;
    }

    @Override
    protected JPanel buatIsi() {
        JButton tombolKembali = tombolBiasa("Kembali");
        tombolKembali.addActionListener(e -> pindahKe(new MenuUtamaFrame(layanan)));

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10));
        bawah.setOpaque(false);
        bawah.add(tombolKembali);

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBorder(BorderFactory.createEmptyBorder(25, 25, 15, 25));
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        muatData();
        return isi;
    }

    private void muatData() {
        DefaultTableModel model = (DefaultTableModel) tabel.getModel();
        model.setRowCount(0);
        try {
            for (Menu m : layanan.tampilkanStok()) {
                model.addRow(new Object[] {
                    m.getNama(), m.getKategori(), rupiah(m.getHarga()), m.getStok()
                });
            }
        } catch (SQLException e) {
            tampilkanPeringatan("Data stok gagal dimuat. Pastikan MySQL sudah menyala.");
        }
    }
}