package gui;

import model.ChatThread;
import model.Message;
import model.Moderator;
import model.User;

import java.util.Locale;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.TextAlignment;

public class ChatView extends BorderPane {
    private final ChatThread thread;
    private final User user;
    private final Runnable onSignOut;
    private final VBox messages = new VBox(12);
    private final ScrollPane scroll = new ScrollPane(messages);
    private final TextField threadSearch = new TextField();
    private final TextField messageSearch = new TextField();
    private final TextArea composer = new TextArea();
    private final Label preview = new Label();
    private final Label feedback = new Label();
    private final HBox threadRow = new HBox(12);

    public ChatView(ChatThread thread, User user, Runnable onSignOut) {
        this.thread = thread;
        this.user = user;
        this.onSignOut = onSignOut;

        getStyleClass().add("chat-screen");
        setLeft(buildSidebar());
        setCenter(buildConversation());
        refreshMessages(true);
        Platform.runLater(composer::requestFocus);
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(16);
        sidebar.getStyleClass().add("thread-sidebar");
        sidebar.setPrefWidth(280);
        sidebar.setMinWidth(240);
        sidebar.setMaxWidth(280);

        Label heading = label("Threads", "threads-title");
        heading.setMaxWidth(Double.MAX_VALUE);

        threadSearch.setPromptText("Search threads");
        threadSearch.setAccessibleText("Search threads");
        threadSearch.getStyleClass().add("thread-search");
        threadSearch.setMaxWidth(Double.MAX_VALUE);
        threadSearch.textProperty().addListener((obs, oldValue, value) -> {
            boolean match = thread.getTitle().toLowerCase(Locale.ROOT)
                .contains(value.strip().toLowerCase(Locale.ROOT));
            threadRow.setVisible(match);
            threadRow.setManaged(match);
        });

        Label title = label(thread.getTitle(), "thread-name");
        preview.getStyleClass().add("thread-preview");
        preview.setMaxWidth(Double.MAX_VALUE);
        VBox details = new VBox(4, title, preview);
        details.setMinWidth(0);
        details.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(details, Priority.ALWAYS);

        Region marker = new Region();
        marker.getStyleClass().add("thread-marker");
        threadRow.getStyleClass().add("selected-thread");
        threadRow.setAlignment(Pos.CENTER_LEFT);
        threadRow.getChildren().addAll(marker, avatar(thread.getTitle(), "thread-avatar"), details);
        threadRow.setOnMouseClicked(event -> {
            messageSearch.clear();
            hideMessageSearch();
            refreshMessages(true);
            composer.requestFocus();
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label name = label(user.getUsername(), "account-name");
        name.setMinWidth(0);
        name.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(name, Priority.ALWAYS);
        Button signOut = iconButton("Sign out", "M 8 2 H 2 V 18 H 8 M 7 10 H 18 M 14 6 L 18 10 L 14 14");
        signOut.setOnAction(event -> onSignOut.run());
        HBox account = new HBox(11, avatar(user.getUsername(), "account-avatar"), name, signOut);
        account.getStyleClass().add("chat-account");
        account.setAlignment(Pos.CENTER_LEFT);

        sidebar.getChildren().addAll(heading, threadSearch, threadRow, spacer, account);
        return sidebar;
    }

    private BorderPane buildConversation() {
        BorderPane conversation = new BorderPane();
        conversation.getStyleClass().add("conversation");
        conversation.setMinWidth(0);

        Label title = label(thread.getTitle(), "conversation-title");
        int count = thread.getParticipantCount();
        Label members = label(count + (count == 1 ? " member" : " members"), "conversation-members");
        VBox details = new VBox(3, title, members);
        details.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button search = iconButton("Search messages", "M 14 8 A 6 6 0 1 1 2 8 A 6 6 0 1 1 14 8 M 12.5 12.5 L 18 18");
        search.setOnAction(event -> {
            if (messageSearch.isVisible()) {
                hideMessageSearch();
            } else {
                messageSearch.setVisible(true);
                messageSearch.requestFocus();
            }
        });
        Button options = iconButton("Thread options", "M 10 3 H 10.1 M 10 10 H 10.1 M 10 17 H 10.1");
        options.setOnAction(event -> showThreadMenu(options));
        HBox header = new HBox(12, avatar(thread.getTitle(), "header-avatar"), details, spacer, search, options);
        header.getStyleClass().add("conversation-header");
        header.setAlignment(Pos.CENTER_LEFT);

        messageSearch.setPromptText("Search messages");
        messageSearch.setAccessibleText("Search messages");
        messageSearch.getStyleClass().add("message-search");
        messageSearch.setVisible(false);
        messageSearch.managedProperty().bind(messageSearch.visibleProperty());
        messageSearch.textProperty().addListener((obs, oldValue, value) -> refreshMessages(false));
        messageSearch.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                hideMessageSearch();
                composer.requestFocus();
                event.consume();
            }
        });
        VBox top = new VBox(header, messageSearch);
        top.getStyleClass().add("conversation-top");

        messages.getStyleClass().add("message-list");
        scroll.getStyleClass().add("message-scroll");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPannable(false);

        composer.setPromptText("Write a message...");
        composer.setAccessibleText("Write a message");
        composer.getStyleClass().add("message-input");
        composer.setWrapText(true);
        composer.setPrefRowCount(1);
        composer.setMinHeight(42);
        composer.setPrefHeight(46);
        composer.setMaxHeight(78);
        composer.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER && !event.isShiftDown()) {
                event.consume();
                sendMessage();
            }
        });
        HBox.setHgrow(composer, Priority.ALWAYS);
        Button send = iconButton("Send message", "M 10 18 V 2 M 3 9 L 10 2 L 17 9");
        send.getStyleClass().add("send-button");
        send.disableProperty().bind(composer.textProperty().isEmpty());
        send.setOnAction(event -> sendMessage());
        HBox input = new HBox(8, composer, send);
        input.setAlignment(Pos.CENTER);
        input.getStyleClass().add("composer");

        feedback.getStyleClass().add("chat-feedback");
        feedback.setWrapText(true);
        feedback.setVisible(false);
        feedback.managedProperty().bind(feedback.visibleProperty());
        VBox bottom = new VBox(6, feedback, input);
        bottom.getStyleClass().add("composer-area");

        conversation.setTop(top);
        conversation.setCenter(scroll);
        conversation.setBottom(bottom);
        return conversation;
    }

    private void hideMessageSearch() {
        messageSearch.clear();
        messageSearch.setVisible(false);
    }

    private void showThreadMenu(Button owner) {
        MenuItem statistics = new MenuItem("Thread statistics");
        statistics.setOnAction(event -> {
            Message[] history = thread.getMessages();
            int deleted = 0;
            for (Message message : history) {
                if (message.isDeleted()) deleted++;
            }
            Alert dialog = new Alert(Alert.AlertType.INFORMATION);
            dialog.initOwner(getScene().getWindow());
            dialog.setTitle(thread.getTitle());
            dialog.setHeaderText("Thread statistics");
            dialog.setContentText("Members: " + thread.getParticipantCount()
                + "\nMessages: " + history.length + "/" + thread.getMessageCapacity()
                + "\nDeleted: " + deleted);
            dialog.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());
            dialog.getDialogPane().getStyleClass().add("chat-dialog");
            dialog.showAndWait();
        });
        ContextMenu menu = new ContextMenu(statistics);
        menu.getStyleClass().add("chat-menu");
        menu.show(owner, javafx.geometry.Side.BOTTOM, 0, 4);
    }

    private void sendMessage() {
        String text = composer.getText();
        if (text.isBlank()) return;
        if (thread.postMessage(user, text) == null) {
            showFeedback("Thread is full. The message was not sent.");
            return;
        }
        composer.clear();
        feedback.setVisible(false);
        hideMessageSearch();
        refreshMessages(true);
        composer.requestFocus();
    }

    private void refreshMessages(boolean toBottom) {
        double position = scroll.getVvalue();
        Message[] history = thread.getMessages();
        String keyword = messageSearch.getText().strip();
        messages.getChildren().clear();
        updatePreview(history);

        Label start = label(keyword.isEmpty() ? "Beginning of conversation" : "Search results", "conversation-caption");
        start.setMaxWidth(Double.MAX_VALUE);
        start.setAlignment(Pos.CENTER);
        messages.getChildren().add(start);

        User previous = null;
        int displayed = 0;
        for (Message message : history) {
            if (!keyword.isEmpty() && !message.matchesKeyword(keyword)) continue;
            boolean grouped = previous != null && previous.equals(message.getSender());
            HBox row = messageRow(message, grouped);
            if (grouped) VBox.setMargin(row, new javafx.geometry.Insets(-7, 0, 0, 0));
            messages.getChildren().add(row);
            previous = message.getSender();
            displayed++;
        }
        if (displayed == 0) {
            Label empty = label(keyword.isEmpty() ? "No messages yet." : "No matching messages.", "conversation-caption");
            empty.setMaxWidth(Double.MAX_VALUE);
            empty.setAlignment(Pos.CENTER);
            messages.getChildren().add(empty);
        }
        Platform.runLater(() -> {
            messages.applyCss();
            messages.layout();
            scroll.layout();
            scroll.setVvalue(toBottom ? 1.0 : position);
        });
    }

    private void updatePreview(Message[] history) {
        if (history.length == 0) {
            preview.setText("No messages yet");
            return;
        }
        Message last = history[history.length - 1];
        String body = last.isDeleted() ? "[deleted]" : last.getBody().replaceAll("\\R", " ");
        preview.setText(last.getSender().getUsername() + ": " + body);
    }

    private HBox messageRow(Message message, boolean grouped) {
        boolean mine = user.equals(message.getSender());
        HBox row = new HBox(8);
        row.setAlignment(mine ? Pos.TOP_RIGHT : Pos.TOP_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);

        Label bubble = label(message.getBody(), mine ? "sent-message" : "received-message");
        bubble.getStyleClass().add("message-bubble");
        bubble.setWrapText(true);
        bubble.setTextAlignment(TextAlignment.LEFT);
        bubble.setMinWidth(0);
        bubble.maxWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
            () -> Math.max(120, Math.min(500, scroll.getViewportBounds().getWidth() * 0.72)),
            scroll.viewportBoundsProperty()));
        if (message.isDeleted()) bubble.getStyleClass().add("deleted-message");
        else bubble.setContextMenu(messageMenu(message));

        VBox content = new VBox(5);
        content.setAlignment(mine ? Pos.TOP_RIGHT : Pos.TOP_LEFT);
        content.setMinWidth(0);
        content.setMaxWidth(Region.USE_PREF_SIZE);
        if (!mine && !grouped) {
            Label sender = label(message.getSender().getUsername(), "message-sender");
            sender.setMaxWidth(230);
            content.getChildren().add(sender);
        }
        content.getChildren().add(bubble);

        if (!mine) {
            StackPane picture = avatar(message.getSender().getUsername(), "message-avatar");
            if (grouped) picture.setOpacity(0);
            row.getChildren().add(picture);
        }
        row.getChildren().add(content);
        return row;
    }

    private ContextMenu messageMenu(Message message) {
        MenuItem copy = new MenuItem("Copy message");
        copy.setOnAction(event -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(message.getBody());
            Clipboard.getSystemClipboard().setContent(content);
        });
        ContextMenu menu = new ContextMenu(copy);
        menu.getStyleClass().add("chat-menu");
        boolean canDelete = user.equals(message.getSender())
            || (user instanceof Moderator moderator && moderator.canDeleteAny());
        if (canDelete) {
            MenuItem delete = new MenuItem("Delete message");
            delete.getStyleClass().add("delete-menu-item");
            delete.setOnAction(event -> {
                if (thread.deleteMessage(message.getMessageId(), user)) {
                    feedback.setVisible(false);
                    refreshMessages(false);
                } else {
                    showFeedback("Unable to delete this message.");
                }
            });
            menu.getItems().add(delete);
        }
        return menu;
    }

    private void showFeedback(String text) {
        feedback.setText(text);
        feedback.setVisible(true);
    }

    private Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    private StackPane avatar(String name, String style) {
        String initial = name.isEmpty() ? "?" : name.substring(0, name.offsetByCodePoints(0, 1)).toUpperCase(Locale.ROOT);
        Label letter = label(initial, "avatar-letter");
        StackPane avatar = new StackPane(letter);
        avatar.getStyleClass().addAll("chat-avatar", style);
        return avatar;
    }

    private Button iconButton(String description, String path) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.getStyleClass().add("chat-icon");
        Button button = new Button();
        button.getStyleClass().add("chat-icon-button");
        button.setGraphic(icon);
        button.setAccessibleText(description);
        button.setTooltip(new Tooltip(description));
        return button;
    }
}
