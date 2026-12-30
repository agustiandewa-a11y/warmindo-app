import dao.UserDAO;
import java.sql.SQLException;
import model.User;

public class App {
    public static void main(String[] args) {
        cobaLogin("wili01", "123");
        cobaLogin("kevin02", "456");
        cobaLogin("kevin02", "salah");
        cobaLogin("budi", "123");
    }

    private static void cobaLogin(String username, String password) {
        try {
            User user = new UserDAO().cariUsername(username);
            if (user == null || !user.cekPassword(password)) {
                System.out.println(username + ": login gagal");
                return;
            }
            System.out.println(username + ": login berhasil, " + user.getNama()
                    + ", role " + user.getRole()
                    + ", boleh kelola menu: " + user.bisaKelolaMenu());
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }
    }
}