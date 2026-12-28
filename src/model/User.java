package model;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class User {
    private String nama;
    private String username;
    private String password;
    private String role; 

    public User(String nama, String username, String password, String role) {
        this.nama = nama;
        this.username = username;
        this.password = hashPassword(password); 
        this.role = role;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    
    public boolean cekPassword(String password) {
        return this.password.equals(hashPassword(password));
    }

    
    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hasil = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hasil) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 tidak tersedia", e);
        }
    }

    
    public boolean isOwner() {
        return role.equals("owner");
    }
}
