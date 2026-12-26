package model;

public class ChatThread {
    private final String title;
    private final User[] participants;
    private int participantCount;

    private final Message[] messages;
    private int messageCount;

    private final StringBuffer transcript;

    public ChatThread(String title, int maxUsers, int maxMessages) {
        this.title = title.trim();
        this.participants = new User[maxUsers];
        this.messages = new Message[maxMessages];
        this.participantCount = 0;
        this.messageCount = 0;
        this.transcript = new StringBuffer("=== " + this.title + " ===\n");
    }

    public boolean addParticipant(User user) {
        if (user == null || participantCount >= participants.length) {
            return false;
        }
        for (int i = 0; i < participantCount; i++) {
            if (participants[i].equals(user)) {
                return false;
            }
        }
        participants[participantCount++] = user;
        return true;
    }

    public Message postMessage(User sender, String rawText) {
        if (sender == null || rawText == null || rawText.trim().length() == 0) {
            return null;
        }
        if (messageCount >= messages.length) {
            return null;
        }
        Message m = new Message(sender, rawText);
        messages[messageCount++] = m;
        transcript.append(m.formatForDisplay()).append('\n');
        return m;
    }

    public boolean deleteMessage(int messageId, User actor) {
        for (int i = 0; i < messageCount; i++) {
            if (messages[i].getMessageId() == messageId) {
                if (messages[i].deleteBy(actor)) {
                    rebuildTranscript();
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    private void rebuildTranscript() {
        transcript.delete(0, transcript.length());
        transcript.append("=== ").append(title).append(" ===\n");
        for (int i = 0; i < messageCount; i++) {
            transcript.append(messages[i].formatForDisplay()).append('\n');
        }
    }

    public String getTitle() {
        return title;
    }

    public int getParticipantCount() {
        return participantCount;
    }

    public int getMessageCapacity() {
        return messages.length;
    }

    public Message[] getMessages() {
        return java.util.Arrays.copyOf(messages, messageCount);
    }

    public String getTranscript() {
        return transcript.toString();
    }

    public void printSearchResults(String keyword) {
        boolean found = false;
        for (int i = 0; i < messageCount; i++) {
            if (messages[i].matchesKeyword(keyword)) {
                Displayable d = messages[i];
                System.out.println(d.formatForDisplay());
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matches.");
        }
    }

    public ThreadStats createStats() {
        return new ThreadStats();
    }

    public class ThreadStats {
        public void print() {
            int deletedCount = 0;
            for (int i = 0; i < messageCount; i++) {
                if (messages[i].isDeleted()) deletedCount++;
            }
            System.out.println("Thread: " + title);
            System.out.println("Participants: " + participantCount + "/" + participants.length);
            System.out.println("Messages: " + messageCount + "/" + messages.length + " (deleted: " + deletedCount + ")");
            System.out.println("Transcript buffer len/cap: " + transcript.length() + "/" + transcript.capacity());
        }
    }
}
