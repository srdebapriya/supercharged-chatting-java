# supercharged-chatting-java

## Requirements

- JDK 21 or later

## Build and Run

### Linux / macOS

```sh
./mvnw javafx:run
```

### Windows

```powershell
.\mvnw.cmd javafx:run
```

Note: `./mvnw clean javafx:run` deletes all previously compiled (*.class) files and recompiles all.
        Not using clean only recompiles changed or newly added (*.java) files.

## Layout

```
src/main/java/model/     users, messages, thread, user storage
src/main/java/gui/       JavaFX screens (entry point: ChatGUI)
src/main/java/console/   terminal version (ChatApp)
src/main/resources/      stylesheets
```

Run the console version:

```sh
./mvnw compile
java -cp target/classes console.ChatApp
```
