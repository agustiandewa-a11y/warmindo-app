package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.LayananPesanan;
import model.User;

public class KelolaAkunFrame extends BaseFrame {
    private LayananPesanan layanan;
    private JTextField inputNama = new JTextField();
    private JTextField inputUsername = new JTextField();
    private JPasswordField inputPassword = new JPasswordField();
    private JTable tabel = buatTabel("Nama", "Username");

    public KelolaAkunFrame(LayananPesanan layanan) {
        super("Kelola Akun Karyawan");
        this.layanan = layanan;
    }

    @Override
    protected JPanel buatIsi() {
        JPanel isi = new JPanel(new BorderLayout(20, 0));
        isi.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        isi.add(buatForm(), BorderLayout.WEST);
        isi.add(buatDaftar(), BorderLayout.CENTER);
        muatData();
        return isi;
    }

    private JPanel buatForm() {
        JButton tombolSimpan = tombolUtama("Simpan");
        tombolSimpan.addActionListener(e -> simpanAkun());

        JPanel form = new JPanel(new GridLayout(7, 1, 0, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        form.add(new JLabel("Nama"));
        form.add(inputNama);
        form.add(new JLabel("Username"));
        form.add(inputUsername);
        form.add(new JLabel("Password"));
        form.add(inputPassword);
        form.add(tombolSimpan);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setOpaque(false);
        kiri.setPreferredSize(new Dimension(300, 0));
        kiri.add(form, BorderLayout.NORTH);
        return kiri;
    }

    private JPanel buatDaftar() {
        JButton tombolHapus = tombolBiasa("Hapus Akun");
        tombolHapus.addActionListener(e -> hapusAkun());
        JButton tombolKembali = tombolBiasa("Kembali");
        tombolKembali.addActionListener(e -> pindahKe(new MenuUtamaFrame(layanan)));

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bawah.setOpaque(false);
        bawah.add(tombolHapus);
        bawah.add(tombolKembali);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(new JScrollPane(tabel), BorderLayout.CENTER);
        kanan.add(bawah, BorderLayout.SOUTH);
        return kanan;
    }

    private void muatData() {
        DefaultTableModel model = (DefaultTableModel) tabel.getModel();
        model.setRowCount(0);
        try {
            for (User u : layanan.getDaftarKaryawan()) {
                model.addRow(new Object[] {u.getNama(), u.getUsername()});
            }
        } catch (SQLException e) {
            tampilkanPeringatan("Data akun gagal dimuat. Pastikan MySQL sudah menyala.");
        }
    }

    private void simpanAkun() {
        try {
            layanan.tambahKaryawan(
                    inputNama.getText().trim(),
                    inputUsername.getText().trim(),
                    new String(inputPassword.getPassword()));
            JOptionPane.showMessageDialog(this, "Akun karyawan berhasil ditambahkan.");
            inputNama.setText("");
            inputUsername.setText("");
            inputPassword.setText("");
            muatData();
        } catch (IllegalArgumentException | IllegalStateException e) {
            tampilkanPeringatan(e.getMessage());
        } catch (SQLException e) {
            tampilkanPeringatan("Akun gagal disimpan. Pastikan MySQL sudah menyala.");
        }
    }

    private void hapusAkun() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) {
            tampilkanPeringatan("Pilih akun yang mau dihapus di tabel.");
            return;
        }

        String username = tabel.getValueAt(baris, 1).toString();
        int jawaban = JOptionPane.showConfirmDialog(this,
                "Hapus akun " + username + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawaban != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            layanan.hapusKaryawan(username);
            muatData();
        } catch (IllegalStateException e) {
            tampilkanPeringatan(e.getMessage());
        } catch (SQLException e) {
            tampilkanPeringatan("Akun gagal dihapus. Pastikan MySQL sudah menyala.");
        }
    }
}