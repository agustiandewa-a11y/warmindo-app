package model;

public class Karyawan extends User {

    public Karyawan(String nama, String username, String password) {
        super(nama, username, password);
    }

    @Override
    public String getRole() {
        return "karyawan";
    }

    @Override
    public boolean bisaKelolaMenu() {
        return false;
    }
}