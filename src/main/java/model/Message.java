package model;

public class Message implements Displayable {
    private static int nextMessageId = 1;

    private final int messageId;
    private final User sender;
    private String body;
    private boolean deleted;

    public Message(User sender, String body) {
        this.messageId = nextMessageId++;
        this.sender = sender;
        this.body = body == null ? "" : body.trim();
        this.deleted = false;
    }

    public int getMessageId() {
        return messageId;
    }

    public User getSender() {
        return sender;
    }

    public String getBody() {
        return body;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public boolean matchesKeyword(String keyword) {
        if (deleted || keyword == null) return false;
        return body.toLowerCase().indexOf(keyword.toLowerCase()) != -1;
    }

    public boolean deleteBy(User actor) {
        boolean isOwner = actor.equals(this.sender);
        boolean isMod = (actor instanceof Moderator) && ((Moderator) actor).canDeleteAny();
        if (isOwner || isMod) {
            this.deleted = true;
            this.body = "[deleted]";
            return true;
        }
        return false;
    }

    public String formatForDisplay() {
        return "#" + messageId + " | " + sender.getUsername() + " [" + sender.getRoleLabel() + "]: " + body;
    }

    public String toString() {
        return formatForDisplay();
    }
}