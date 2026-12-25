# Supercharged Chat: User Manual

## 1. What it is

A chat room named **General**, shared by people using the same computer. To talk to each other, one person signs out and the next signs in.

**Nothing is saved.** Closing the app erases all new accounts and messages.

## 2. Accounts

Two accounts exist from the start:

| Username | Password | Can delete |
|----------|----------|------------|
| admin    | admin123 | Anyone's messages |
| alice    | pass123  | Own messages only |

### Create an account

1. On the sign-in screen, click **Sign up**.
2. Enter a username, a password and the password again.
3. Click **Create account** or press Enter.
4. Sign in with the new account.

Usernames ignore capitals (`Sam` and `sam` are the same). Passwords do not. The app holds 10 accounts, including the two above.

### Sign in and out

Enter your username and password, then click **Sign in**. The eye icon shows or hides the password. To sign out, click the exit icon at the bottom left, next to your name.

## 3. Messages

- **Send:** type in the box at the bottom, then press Enter or click the arrow.
- **New line:** press Shift+Enter.
- **Read:** your messages are on the right, others are on the left.
- **Copy:** right-click a message and choose **Copy message**.
- **Delete:** right-click a message and choose **Delete message**. There is no confirmation and no undo. The message then shows as `[deleted]`.

The room holds 50 messages. Deleted messages still count. When it is full, nothing more can be sent until the app is restarted, which erases everything.

## 4. Search and statistics

- **Search messages:** click the magnifier at the top right and type. Press Esc or click the magnifier again to close.
- **Search threads:** the box in the left sidebar filters by thread name. There is only General.
- **Statistics:** click the three dots, then **Thread statistics**, to see the number of members, messages and deleted messages.

## 5. Error messages

| Message | What to do |
|---------|------------|
| Enter a username and password. | Fill in both fields. |
| Incorrect username or password. | Check both. Passwords are case-sensitive. |
| Passwords do not match. | Retype both password fields. |
| Username already taken. | Choose another name. |
| Registration failed. User limit may be reached. | All 10 accounts are in use. |
| Thread is full. The message was not sent. | The 50-message limit is reached. |

## 6. Text version

The same chat can run in a terminal. It keeps its own separate accounts and messages. Type a number and press Enter.

| Number | Action |
|--------|--------|
| 1 | Register a new account (then log in with 2) |
| 2 | Log in, or switch to another account |
| 3 | Post a message (login required) |
| 4 | View all messages with their ID numbers |
| 5 | Search by keyword |
| 6 | Delete a message by ID number (login required) |
| 7 | Show statistics |
| 0 | Exit |
