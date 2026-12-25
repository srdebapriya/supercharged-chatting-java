package model;

public class UserStore {
    private final User[] users;
    private int count;

    public UserStore(int capacity) {
        this.users = new User[capacity];
        this.count = 0;
    }

    public boolean add(User user) {
        if (user == null || count >= users.length) {
            return false;
        }
        if (findByUsername(user.getUsername()) != null) {
            return false;
        }
        users[count++] = user;
        return true;
    }

    public User register(String username, String password) {
        if (username == null || username.trim().length() == 0 || password == null) {
            return null;
        }
        User created = new RegularUser(username, password);
        return add(created) ? created : null;
    }

    public User findByUsername(String username) {
        if (username == null) return null;
        String target = username.trim();
        for (int i = 0; i < count; i++) {
            if (users[i].getUsername().equalsIgnoreCase(target)) {
                return users[i];
            }
        }
        return null;
    }

    public User authenticate(String username, String password) {
        User candidate = findByUsername(username);
        if (candidate != null && candidate.verifyPassword(password)) {
            return candidate;
        }
        return null;
    }
}