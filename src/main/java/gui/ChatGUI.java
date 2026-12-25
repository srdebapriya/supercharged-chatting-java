package gui;

import model.ChatThread;
import model.Moderator;
import model.RegularUser;
import model.User;
import model.UserStore;

import java.util.Objects;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ChatGUI extends Application {
    private final UserStore userStore = new UserStore(10);
    private final ChatThread thread = new ChatThread("General", 10, 50);
    private Scene scene;
    private Stage stage;
    private User activeUser;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        User admin = new Moderator("admin", "admin123", true);
        User alice = new RegularUser("alice", "pass123");
        userStore.add(admin);
        userStore.add(alice);
        thread.addParticipant(admin);
        thread.addParticipant(alice);

        scene = new Scene(new AuthView(userStore, this::showSignedIn), 680, 550);
        scene.getStylesheets().addAll(
            stylesheet("style.css"),
            stylesheet("auth.css"),
            stylesheet("chat.css")
        );

        stage.setTitle("Supercharged Chat");
        stage.setMinWidth(480);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    private String stylesheet(String name) {
        return Objects.requireNonNull(getClass().getResource("/" + name),
            "Missing stylesheet: " + name).toExternalForm();
    }

    private void showAuth() {
        activeUser = null;
        scene.setRoot(new AuthView(userStore, this::showSignedIn));
        stage.setMinWidth(480);
        stage.setMinHeight(560);
        if (!stage.isMaximized() && !stage.isFullScreen()) {
            stage.setWidth(680);
            stage.setHeight(590);
        }
    }

    private void showSignedIn(User user) {
        activeUser = user;
        thread.addParticipant(user);
        scene.setRoot(new ChatView(thread, activeUser, this::showAuth));
        stage.setMinWidth(740);
        stage.setMinHeight(500);
        if (!stage.isMaximized() && !stage.isFullScreen()) {
            stage.setWidth(1100);
            stage.setHeight(720);
            stage.centerOnScreen();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
