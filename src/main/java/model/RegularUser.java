package model;

public class RegularUser extends User {
    public RegularUser(String username, String password) {
        super(username, password);
    }

    public String getRoleLabel() {
        return "USER";
    }
}