package model;

public abstract class User implements Authenticatable, Displayable {
    private static int nextId = 1;

    private final int userId;
    private String username;
    private String password;

    public User(String username, String password) {
        this.userId = nextId++;
        this.username = username.trim();
        this.password = password;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username != null && username.trim().length() > 0) {
            this.username = username.trim();
        }
    }

    public boolean verifyPassword(String attempt) {
        return attempt != null && this.password.equals(attempt);
    }

    public abstract String getRoleLabel();

    public String formatForDisplay() {
        return "[" + getRoleLabel() + "] " + username + " (#" + userId + ")";
    }

    public String toString() {
        return formatForDisplay();
    }

    public boolean equals(Object ob) {
        if (this == ob) return true;
        if (!(ob instanceof User)) return false;
        User other = (User) ob;
        return this.userId == other.userId;
    }
}