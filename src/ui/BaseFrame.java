package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.ItemPesanan;
import model.Menu;

public abstract class BaseFrame extends JFrame {
    protected static final Color MERAH = new Color(227, 30, 36);
    protected static final Color KUNING = new Color(255, 230, 0);
    protected static final Color KUNING_MUDA = new Color(255, 246, 179);
    protected static final Color HIJAU = new Color(27, 163, 74);
    protected static final Color KREM = new Color(255, 253, 245);
    private static final Color GARIS = new Color(230, 218, 175);

    static {
        Border garisTepi = BorderFactory.createLineBorder(GARIS);
        Border kotakIsian = BorderFactory.createCompoundBorder(
                garisTepi, BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("TextField.border", kotakIsian);
        UIManager.put("PasswordField.border", kotakIsian);
        UIManager.put("ScrollPane.border", garisTepi);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", KUNING_MUDA);
        UIManager.put("ComboBox.selectionForeground", Color.BLACK);
        UIManager.put("ComboBox.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("TextField.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Label.font", new Font("Segoe UI", Font.BOLD, 13));
    }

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
        JButton tombol = new TombolBulat(teks);
        tombol.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tombol.setBackground(latar);
        tombol.setForeground(warnaTeks);
        tombol.setBorder(BorderFactory.createEmptyBorder(9, 4, 9, 4));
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
        tabel.setRowHeight(36);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(GARIS);
        tabel.setFillsViewportHeight(true);
        tabel.setSelectionBackground(KUNING_MUDA);
        tabel.setSelectionForeground(Color.BLACK);
        tabel.setDefaultRenderer(Object.class, new SelTabel(false));
        tabel.getTableHeader().setDefaultRenderer(new SelTabel(true));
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

    private static class TombolBulat extends JButton {
        TombolBulat(String teks) {
            super(teks);
            setContentAreaFilled(false);
            setFocusPainted(false);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension ukuran = super.getPreferredSize();
            return new Dimension(ukuran.width + 28, ukuran.height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? getBackground().darker() : getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(MERAH);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class SelTabel extends DefaultTableCellRenderer {
        private boolean kepala;

        SelTabel(boolean kepala) {
            this.kepala = kepala;
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai,
                boolean dipilih, boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, dipilih, false, baris, kolom);
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            if (kepala) {
                setFont(new Font("Segoe UI", Font.BOLD, 14));
                setBackground(KUNING_MUDA);
            }
            return this;
        }
    }
}