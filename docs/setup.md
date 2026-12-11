# Windows and IntelliJ setup

## 1. JDK and Maven

This machine has Temurin JDK 25.0.4.1 and IntelliJ IDEA 2026.2.3. Java and javac are on PATH; a standalone `mvn` command is not. Use the standard Maven wrapper (`mvnw.cmd`) included in this repository. IntelliJ's bundled Maven was used only to generate the wrapper.

Open PowerShell in the repository root. Run the commands in the [README](../README.md#windows-quick-start). `JAVA_HOME` points to the JDK directory, not `bin` or `java.exe`. The `$env:` assignments apply only to that PowerShell session. A new terminal needs them again unless Windows already defines JAVA_HOME.

For a persistent Windows setup, search Start for **Edit environment variables for your account**. Set user variable `JAVA_HOME` to your JDK directory; add `%JAVA_HOME%\bin` to your user Path if Java is not already available. Keep existing Path entries. Reopen PowerShell and IntelliJ afterward. A system-wide setting and administrator access are unnecessary. The session-only commands also work if you prefer not to change persistent settings.

Expected checks: `java -version` and `javac -version` report 25; `.\mvnw.cmd -version` reports Maven 3.9.16 and Java 25. The wrapper and Maven use public Maven Central; allow the first download to finish.

## 2. Open the existing project in IntelliJ

1. **File → Open**, select the root `BytePets` folder (or `pom.xml`), and open it as a project. Choose a new window if another assignment is open. Do not generate a second Maven/JavaFX project inside it.
2. If IntelliJ asks whether you trust the project, review and answer that prompt yourself.
3. **File → Project Structure → Project**: choose **JDK 25** as Project SDK. If missing, use **Add SDK → JDK** and select your installed JDK folder. Set Language level to **SDK default** (25), with no preview features.
4. **File → Settings → Build, Execution, Deployment → Build Tools → Maven**: select **Use Maven wrapper** as Maven home path when offered. Otherwise bundled Maven 3.9.16 works too. Under **Importing**, set the importer JDK to **Project JDK / 25**. Under **Runner**, set JRE to **Project JDK / 25**. Labels may vary slightly by IDE version.
5. Open **View → Tool Windows → Maven** and click **Reload All Maven Projects**. If no Maven project appears, right-click `pom.xml` and choose **Add as Maven Project**. Let dependency download/indexing finish.
6. In the Maven window, run **Lifecycle → test**. It should discover the JUnit Jupiter resource check. Later gameplay tests will run here too.
7. In the Maven window, run **Plugins → javafx → javafx:run**, or create **Run → Edit Configurations → + → Maven**, name it `BytePets`, set working directory to the project root and command line to `javafx:run`. Run that Maven configuration. This avoids manually supplying JavaFX VM/module paths.
8. The **BytePets — Setup Check** window should show a heading, status message and **Check setup** button. Clicking the button changes the message. Close the window; the Maven run should exit successfully.

The Project SDK compiles/resolves Java code in the IDE. The Maven importer loads dependencies. The Maven runner actually executes build/run goals. Keeping all three on Java 25 avoids version mismatches. IntelliJ's own bundled runtime is separate and does not need changing.

## 3. What the files do

- `pom.xml`: declares the JDK release, JavaFX dependency, test-only JUnit dependency and build/test/run plugins. JavaFX Controls brings its Base/Graphics dependencies and platform libraries through Maven.
- `BytePetsApp.start(...)`: creates a small scene, attaches CSS and displays a Stage (desktop window). The button checks event handling, not pet gameplay.
- `ApplicationResourcesTest`: confirms the required CSS can be loaded from the runtime classpath. It runs through JUnit 5 without opening a GUI.
- `mvnw.cmd`, `mvnw`, `.mvn/wrapper/`: standard Apache Maven wrapper bootstrap files, not a custom launcher or installer.
- `--enable-native-access=javafx.graphics`: lets JavaFX call the native desktop libraries on this JDK; it is scoped to the JavaFX graphics module.

No manual JavaFX SDK, FXML, `module-info.java`, extra IntelliJ plugin, custom installer or global Maven installation is needed.

## 4. Troubleshooting

| Symptom | Check |
| --- | --- |
| `mvn` is not recognized | Use `.\mvnw.cmd` from the root, not `mvn` |
| JAVA_HOME error | Select the JDK directory; verify `Test-Path "$env:JAVA_HOME\bin\javac.exe"` |
| `release version 25 not supported` / class version error | Check `.\mvnw.cmd -version`, Project SDK and Maven runner/importer; all should use 25 |
| JavaFX runtime/components missing when clicking a Java main gutter icon | Use the Maven `javafx:run` configuration described above |
| Red imports / dependencies unavailable | Reload Maven, confirm internet access and disable Maven offline mode while downloading |
| Wrapper/dependency download fails | Check internet/proxy access to Maven Central; keep the build versions pinned rather than downloading random JARs |
| Process keeps running | Close the setup window, or stop this project's run configuration |

Official references: [OpenJFX Maven setup](https://openjfx.io/openjfx-docs/maven), [JavaFX 25 JDK compatibility](https://openjfx.io/highlights/25/), [IntelliJ Maven support](https://www.jetbrains.com/help/idea/maven-support.html), [Apache Maven wrapper](https://maven.apache.org/wrapper/), [JUnit 5 guide](https://docs.junit.org/5.14.5/user-guide/).
