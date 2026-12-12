# BytePets

CS3560 final project, Part 1: a single-process JavaFX virtual pet application. Repository: [Umar-Azizadah/BytePets](https://github.com/Umar-Azizadah/BytePets).

**Current stage:** roadmap Steps 1–10 complete. The approved controller/activity-selection refactorings passed all 203 tests and a focused UI check. `part1-initial` still preserves the pre-refactoring version; Step 11 final verification/tagging remains pending. See [refactoring evidence](docs/refactoring.md#step-10-implementation-evidence--december-11-2026) and [test results](docs/testing.md).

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

Local storage uses one explicit slot at `user.home/.bytepets/pet.properties` (normally `.bytepets` inside your Windows user folder). Save writes the current pet; successful Load restores it and clears Undo. The backend provides these operations now; their screen controls arrive in Step 8. Tests use isolated temporary paths rather than this personal save slot.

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
