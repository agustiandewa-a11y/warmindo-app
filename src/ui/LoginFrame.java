package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.LayananPesanan;
import model.User;

public class LoginFrame extends BaseFrame {
    private LayananPesanan layanan;
    private JTextField inputUsername = new JTextField();
    private JPasswordField inputPassword = new JPasswordField();

    public LoginFrame(LayananPesanan layanan) {
        super("Login");
        this.layanan = layanan;
    }

    @Override
    protected JPanel buatIsi() {
        JLabel nama = new JLabel("Warmindo", SwingConstants.CENTER);
        nama.setFont(new Font("Segoe UI", Font.BOLD, 26));
        nama.setForeground(MERAH);

        JButton tombolMasuk = tombolUtama("Masuk");
        tombolMasuk.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(tombolMasuk);

        JPanel kartu = new JPanel(new GridLayout(6, 1, 0, 8));
        kartu.setBackground(Color.WHITE);
        kartu.setPreferredSize(new Dimension(380, 340));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KUNING, 2),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)));
        kartu.add(nama);
        kartu.add(new JLabel("Username"));
        kartu.add(inputUsername);
        kartu.add(new JLabel("Password"));
        kartu.add(inputPassword);
        kartu.add(tombolMasuk);

        JPanel isi = new JPanel(new GridBagLayout());
        isi.add(kartu);
        return isi;
    }

    private void prosesLogin() {
        String username = inputUsername.getText().trim();
        String password = new String(inputPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            tampilkanPeringatan("Username dan password wajib diisi.");
            return;
        }

        try {
            User user = layanan.login(username, password);
            JOptionPane.showMessageDialog(this,
                    "Selamat datang, " + user.getNama() + "\nRole: " + user.getRole());
        } catch (IllegalArgumentException e) {
            tampilkanPeringatan(e.getMessage());
            inputPassword.setText("");
        } catch (SQLException e) {
            tampilkanPeringatan("Database tidak bisa dihubungi. Pastikan MySQL sudah menyala.");
        }
    }
}