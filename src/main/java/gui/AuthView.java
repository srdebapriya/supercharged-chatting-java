package gui;

import model.User;
import model.UserStore;

import java.util.function.Consumer;

import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

public class AuthView extends StackPane {
    private final UserStore userStore;
    private final Consumer<User> onAuthenticated;
    private final VBox form = new VBox(12);

    public AuthView(UserStore userStore, Consumer<User> onAuthenticated) {
        this.userStore = userStore;
        this.onAuthenticated = onAuthenticated;

        getStyleClass().add("auth-screen");
        form.getStyleClass().add("auth-form");
        form.setAlignment(Pos.CENTER);
        form.setMaxSize(340, Region.USE_PREF_SIZE);
        getChildren().add(form);

        showForm(false, "", "");
    }

    private void showForm(boolean signingUp, String savedUsername, String notice) {
        form.getChildren().clear();

        Region placeholder = new Region();
        placeholder.getStyleClass().add("logo-placeholder");
        StackPane logo = new StackPane(placeholder);
        logo.getStyleClass().add("auth-logo");

        Label brand = new Label("supercharged");
        brand.getStyleClass().add("auth-brand");

        Label title = new Label(signingUp ? "Create account" : "Sign in");
        title.getStyleClass().add("auth-title");

        VBox heading = new VBox(14, logo, brand, title);
        heading.setAlignment(Pos.CENTER);
        heading.getStyleClass().add("auth-heading");

        TextField username = new TextField(savedUsername);
        username.setPromptText("Username");
        username.setAccessibleText("Username");
        username.getStyleClass().add("auth-input");
        username.setMaxWidth(Double.MAX_VALUE);

        PasswordInput password = new PasswordInput("Password");
        PasswordInput confirm = new PasswordInput("Confirm password");

        VBox fields = new VBox(13, username, password);
        if (signingUp) {
            fields.getChildren().add(confirm);
        }

        Label feedback = new Label();
        feedback.getStyleClass().add("auth-feedback");
        feedback.setWrapText(true);
        feedback.setMaxWidth(Double.MAX_VALUE);
        feedback.managedProperty().bind(feedback.visibleProperty());
        feedback.setVisible(false);
        if (!notice.isEmpty()) {
            showFeedback(feedback, notice, false);
        }

        Button submit = new Button(signingUp ? "Create account" : "Sign in");
        submit.getStyleClass().add("primary-button");
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setDefaultButton(true); // Enter submits the form.
        submit.setOnAction(event -> {
            String name = username.getText().trim();
            String pass = password.getPassword();

            if (name.isEmpty() || pass.isBlank()) {
                showFeedback(feedback, "Enter a username and password.", true);
                return;
            }

            if (signingUp) {
                if (!pass.equals(confirm.getPassword())) {
                    showFeedback(feedback, "Passwords do not match.", true);
                    return;
                }
                if (userStore.findByUsername(name) != null) {
                    showFeedback(feedback, "Username already taken.", true);
                    return;
                }
                User created = userStore.register(name, pass);
                if (created == null) {
                    showFeedback(feedback, "Registration failed. User limit may be reached.", true);
                    return;
                }
                showForm(false, created.getUsername(), "Account created. Sign in.");
            } else {
                User user = userStore.authenticate(name, pass);
                if (user == null) {
                    showFeedback(feedback, "Incorrect username or password.", true);
                    return;
                }
                onAuthenticated.accept(user);
            }
        });

        Label question = new Label(signingUp ? "Already have an account?" : "New here?");
        question.getStyleClass().add("auth-muted");
        Button switchMode = new Button(signingUp ? "Sign in" : "Sign up");
        switchMode.getStyleClass().add("auth-link");
        switchMode.setOnAction(event -> showForm(!signingUp, username.getText(), ""));

        HBox navigation = new HBox(5, question, switchMode);
        navigation.getStyleClass().add("auth-navigation");
        navigation.setAlignment(Pos.CENTER);

        form.getChildren().addAll(heading, fields, feedback, submit, navigation);
    }

    private void showFeedback(Label label, String message, boolean error) {
        label.setText(message);
        label.getStyleClass().removeAll("auth-error", "auth-notice");
        label.getStyleClass().add(error ? "auth-error" : "auth-notice");
        label.setVisible(true);
    }

    // A reusable password field with a show/hide button.
    private static class PasswordInput extends HBox {
        private final PasswordField hidden = new PasswordField();
        private final TextField visible = new TextField();
        private boolean revealed = false;

        private static final PseudoClass FIELD_FOCUSED =
            PseudoClass.getPseudoClass("field-focused");

        PasswordInput(String prompt) {
            getStyleClass().add("password-box");
            setAlignment(Pos.CENTER_LEFT);

            hidden.setPromptText(prompt);
            visible.setPromptText(prompt);
            hidden.setAccessibleText(prompt);
            visible.setAccessibleText(prompt);
            hidden.getStyleClass().add("password-input");
            visible.getStyleClass().add("password-input");
            hidden.setMaxWidth(Double.MAX_VALUE);
            visible.setMaxWidth(Double.MAX_VALUE);

            // Both controls always contain the same password.
            visible.textProperty().bindBidirectional(hidden.textProperty());
            visible.setVisible(false);
            visible.managedProperty().bind(visible.visibleProperty());
            hidden.managedProperty().bind(hidden.visibleProperty());

            StackPane input = new StackPane(hidden, visible);
            HBox.setHgrow(input, Priority.ALWAYS);
            input.setMinWidth(0);

            SVGPath eye = new SVGPath();
            eye.setContent("M 1 8 Q 8 -1 15 8 Q 8 17 1 8 Z M 10.5 8 A 2.5 2.5 0 1 1 5.5 8 A 2.5 2.5 0 1 1 10.5 8");
            eye.getStyleClass().add("password-eye");

            Button toggle = new Button();
            toggle.getStyleClass().add("password-toggle");
            toggle.setGraphic(eye);
            toggle.setAccessibleText("Show " + prompt.toLowerCase());
            toggle.setOnAction(event -> {
                revealed = !revealed;
                hidden.setVisible(!revealed);
                visible.setVisible(revealed);
                toggle.setAccessibleText((revealed ? "Hide " : "Show ") + prompt.toLowerCase());
                eye.setContent(revealed
                    ? "M 1 8 Q 8 -1 15 8 Q 8 17 1 8 Z M 2 15 L 14 1"
                    : "M 1 8 Q 8 -1 15 8 Q 8 17 1 8 Z M 10.5 8 A 2.5 2.5 0 1 1 5.5 8 A 2.5 2.5 0 1 1 10.5 8");
                TextField current = revealed ? visible : hidden;
                current.requestFocus();
                current.positionCaret(current.getLength());
            });

            hidden.focusedProperty().addListener((obs, before, now) -> updateFocus(toggle));
            visible.focusedProperty().addListener((obs, before, now) -> updateFocus(toggle));
            toggle.focusedProperty().addListener((obs, before, now) -> updateFocus(toggle));
            getChildren().addAll(input, toggle);
        }

        private void updateFocus(Button toggle) {
            pseudoClassStateChanged(FIELD_FOCUSED,
                hidden.isFocused() || visible.isFocused() || toggle.isFocused());
        }

        String getPassword() {
            return hidden.getText();
        }
    }
}
