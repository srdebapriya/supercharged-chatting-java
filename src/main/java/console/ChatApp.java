package console;

import model.ChatThread;
import model.Message;
import model.Moderator;
import model.RegularUser;
import model.User;
import model.UserStore;

import java.util.Scanner;

public class ChatApp {
    private static final int MAX_USERS = 10;
    private static final int MAX_MESSAGES = 50;

    private final Scanner sc;
    private final UserStore userStore;
    private final ChatThread thread;
    private User activeUser;

    public ChatApp() {
        this.sc = new Scanner(System.in);
        this.userStore = new UserStore(MAX_USERS);
        this.thread = new ChatThread("General", MAX_USERS, MAX_MESSAGES);
        this.activeUser = null;
        seedDefaults();
    }

    private void seedDefaults() {
        User admin = new Moderator("admin", "admin123", true);
        User alice = new RegularUser("alice", "pass123");
        userStore.add(admin);
        userStore.add(alice);
        thread.addParticipant(admin);
        thread.addParticipant(alice);
    }

    private void handleRegister() {
        System.out.print("Username: ");
        String name = sc.nextLine();
        System.out.print("Password: ");
        String pass = sc.nextLine();

        User created = userStore.register(name, pass);
        if (created == null) {
            System.out.println("Registration failed (invalid, duplicate, or limit reached).");
            return;
        }
        thread.addParticipant(created);
        System.out.println("Registered: " + created);
    }

    private void handleLogin() {
        System.out.print("Username: ");
        String name = sc.nextLine();
        System.out.print("Password: ");
        String pass = sc.nextLine();

        User candidate = userStore.authenticate(name, pass);
        if (candidate == null) {
            System.out.println("Invalid credentials.");
            return;
        }
        activeUser = candidate;
        System.out.println("Logged in as " + activeUser);
    }

    private void handlePost() {
        if (activeUser == null) {
            System.out.println("Login required.");
            return;
        }
        System.out.print("Message: ");
        Message posted = thread.postMessage(activeUser, sc.nextLine());
        System.out.println(posted == null ? "Post failed." : "Sent: " + posted);
    }

    private void handleDelete() {
        if (activeUser == null) {
            System.out.println("Login required.");
            return;
        }
        System.out.print("Message ID: ");
        if (!sc.hasNextInt()) {
            sc.nextLine();
            System.out.println("Invalid ID.");
            return;
        }
        int id = sc.nextInt();
        sc.nextLine();
        System.out.println(thread.deleteMessage(id, activeUser) ? "Deleted." : "Denied or not found.");
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\nActive: " + (activeUser == null ? "none" : activeUser.formatForDisplay()));
            System.out.println("1.Register  2.Login  3.Post  4.View  5.Search  6.Delete  7.Stats  0.Exit");
            System.out.print("> ");

            if (!sc.hasNextInt()) {
                if (!sc.hasNextLine()) break;
                sc.nextLine();
                continue;
            }
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: handleRegister(); break;
                case 2: handleLogin(); break;
                case 3: handlePost(); break;
                case 4: System.out.print(thread.getTranscript()); break;
                case 5:
                    System.out.print("Keyword: ");
                    thread.printSearchResults(sc.nextLine());
                    break;
                case 6: handleDelete(); break;
                case 7: thread.createStats().print(); break;
                case 0: running = false; break;
                default: System.out.println("Unknown option.");
            }
        }
        sc.close();
    }

    public static void main(String[] args) {
        new ChatApp().run();
    }
}