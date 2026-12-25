package model;

public class Moderator extends User {
    private boolean canDeleteAny;

    public Moderator(String username, String password, boolean canDeleteAny) {
        super(username, password);
        this.canDeleteAny = canDeleteAny;
    }

    public boolean canDeleteAny() {
        return canDeleteAny;
    }

    public String getRoleLabel() {
        return canDeleteAny ? "MOD+" : "MOD";
    }

    public String formatForDisplay() {
        return super.formatForDisplay() + " *";
    }
}