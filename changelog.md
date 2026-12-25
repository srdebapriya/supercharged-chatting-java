# Changelog

## 1.0

- Initial terminal-based chat app (MVP).

## 1.1

- Added Maven and JavaFX.
- Added `ChatGUI.java` as the GUI entry point.
- Kept `ChatApp.java` for console testing.
- Maven handles compilation and running through `pom.xml`.
- Configured Maven to use Java and CSS files in the root directory.
- Added Maven Wrapper to build and run without installing Maven separately.
- Updated `README.md` with build instructions.

## 1.2

- Added `AuthView.java` for sign-in and sign-up screens.
- Connected the GUI to the existing authentication system.
- Added `style.css` for shared styling and `auth.css` for authentication screens.

## 1.3

- Changed `ChatThread.java` to add four getters.
- Added `ChatView.java` and `chat.css` for screen after sign-in.
- Modified `ChatGUI.java` to include `ChatView.java` and `chat.css`.

## 1.4

- Moved sources to the standard Maven layout: `src/main/java` and `src/main/resources`.
- Split classes into `model`, `gui` and `console` packages.
- Simplified `pom.xml`; main class is now `gui.ChatGUI`.
