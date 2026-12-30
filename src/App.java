import javax.swing.SwingUtilities;
import model.LayananPesanan;
import ui.LoginFrame;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame(new LayananPesanan()).tampilkan());
    }
}