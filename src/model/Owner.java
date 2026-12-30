package model;

public class Owner extends User {

    public Owner(String nama, String username, String password) {
        super(nama, username, password);
    }

    @Override
    public String getRole() {
        return "owner";
    }

    @Override
    public boolean bisaKelolaMenu() {
        return true;
    }
}