import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ChatGUI extends Application {
    private final UserStore userStore = new UserStore(10);
    private Scene scene;
    private User activeUser;

    @Override
    public void start(Stage stage) {
        userStore.add(new Moderator("admin", "admin123", true));
        userStore.add(new RegularUser("alice", "pass123"));

        scene = new Scene(new AuthView(userStore, this::showSignedIn), 680, 550);
        scene.getStylesheets().addAll(
            getClass().getResource("/style.css").toExternalForm(),
            getClass().getResource("/auth.css").toExternalForm()
        );

        stage.setTitle("Supercharged Chat");
        stage.setMinWidth(480);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    private void showAuth() {
        activeUser = null;
        scene.setRoot(new AuthView(userStore, this::showSignedIn));
    }

    // Temporary destination until the chat interface is implemented.
    private void showSignedIn(User user) {
        activeUser = user;

        Label title = new Label("Signed in");
        title.getStyleClass().add("auth-title");

        Label name = new Label(activeUser.getUsername());
        name.getStyleClass().add("auth-muted");

        Button signOut = new Button("Sign out");
        signOut.getStyleClass().add("primary-button");
        signOut.setMaxWidth(Double.MAX_VALUE);
        signOut.setOnAction(event -> showAuth());

        VBox content = new VBox(18, title, name, signOut);
        content.setAlignment(Pos.CENTER);
        content.setMaxSize(340, VBox.USE_PREF_SIZE);

        StackPane root = new StackPane(content);
        root.getStyleClass().add("auth-screen");
        scene.setRoot(root);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
