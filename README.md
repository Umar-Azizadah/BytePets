# BytePets

CS3560 final project, Part 1: a single-process JavaFX virtual pet application. Repository: [Umar-Azizadah/BytePets](https://github.com/Umar-Azizadah/BytePets).
BytePets is a virtual pet desktop application inspired by retro virtual pet games. Users can adopt either Oshawott or Kirby, give their pet a nickname, and interact with their companion through feeding, training, gentle play, and sleeping.
Each pet has hunger, happiness, energy, and coin statistics that change depending on the user's actions. Pets also have different moods that influence which activities they can perform. Users can customize their pet with accessories, undo their most recent successful action, and save or load their progress.
The application uses a stylized JavaFX interface with animated pixel-art sprites and character-specific visual themes.

**Current stage:** roadmap Steps 1–11 complete. The refactored application passed all 203 tests and Maven launch/shutdown from a fresh local checkout. Local tags `part1-initial` and `part1-final` preserve the before/after versions.See [refactoring evidence](docs/refactoring.md#step-10-implementation-evidence--december-11-2026) and [test results](docs/testing.md).

## Video Demonstration
[Combined Video of part 1 and 2](https://www.youtube.com/watch?v=ytZkuVCl4Jk)

## Windows quick start

Prerequisites: a 64-bit JDK **25**, Git and internet access for the first dependency download. IntelliJ IDEA is recommended. Maven and JavaFX are managed by the project; no separate JavaFX SDK or global Maven install is needed.

In PowerShell, from the repository root:

```powershell
# Use your actual JDK directory, without the trailing \bin.
$env:JAVA_HOME = 'C:\Users\umara\AppData\Local\Programs\Eclipse Adoptium\jdk-25.0.4.101-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

java -version
.\mvnw.cmd -version
.\mvnw.cmd clean test
.\mvnw.cmd javafx:run
```

The first wrapper run downloads Maven; the first build downloads dependencies. Close the window to end `javafx:run`. On macOS/Linux with JDK 25: `sh mvnw clean test` and `sh mvnw javafx:run`; the Windows launch is the verified target.

See [Windows and IntelliJ setup](docs/setup.md) for the exact IDE steps and troubleshooting. The JDK path above is machine-specific; do not copy it unchanged on another computer.

Local storage uses one explicit slot at `user.home/.bytepets/pet.properties` (normally `.bytepets` inside your Windows user folder). The pet screen provides Save/Load; successful Load restores the pet and clears Undo. Tests use isolated temporary paths rather than this personal save slot.

## Build choices

- Java 25, JavaFX Controls 25.0.5, Maven 3.9.16 (wrapper), JUnit Jupiter **5.14.5**.
- Compiler plugin 3.16.0, Surefire 3.6.1, JavaFX Maven plugin 0.0.8.
- Non-modular Maven project, programmatic JavaFX layout and CSS; no FXML or extra runtime libraries.
- `pom.xml` pins dependency/plugin versions; `.mvn/wrapper/maven-wrapper.properties` pins Maven.

## Project documentation

- [Approved Part 1 plan and requirement mapping](docs/PART1_PLAN.md)
- [Context and requirements](docs/requirements.md), [use cases](docs/use-cases.md)
- [UI design](docs/ui-design.md), [supplied artwork and attribution](docs/assets.md)
- [Architecture and UML design specifications](docs/architecture.md), [acceptance criteria](docs/acceptance-criteria.md), [pattern implementation](docs/patterns.md), [verification results](docs/testing.md)
- [Refactoring evidence policy](docs/refactoring.md), [actual AI prompts](docs/ai/prompts.md)

The professor's original assignment stays in `docs/assignment/` locally and is ignored by Git. Build output, local saves and IntelliJ machine settings are also ignored. No custom installer or distribution packaging is required by this project plan.
