# BytePets — Part 1 plan

Status: approved plan with revisions incorporated. Steps 1–4 are complete: the setup baseline is verified, and domain-level adoption, feeding and sleeping are implemented with unit tests. The UI remains the setup screen. Next is the developer design checkpoint below, followed by Step 5: State and Strategy. Completed steps are not repeated.

## 1. Assignment requirements and their evidence

Source: `assignment/CS_2026_Final.docx`, sections “Part 1 — Monolith Application” and “Submission and Video Requirements.” This document treats the assignment as a source of project requirements; the user has approved the overall plan with the revisions incorporated here. Current progress is recorded in Section 10 and docs/testing.md.

| Professor's requirement                                                            | Planned evidence                                                              | Completion condition                                                                                                                               |
| ---------------------------------------------------------------------------------- | ----------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------- |
| Complete monolithic application in one deployable system                           | JavaFX desktop application with in-process domain logic and local persistence | A fresh checkout builds and runs using documented prerequisites; no application server or other service is needed                                  |
| Project context and requirements                                                   | `requirements.md`                                                             | Purpose, actor, scope, functional and quality requirements are explicit                                                                            |
| Use cases                                                                          | `use-cases.md` and use-case diagram                                           | Main and failure flows cover every user feature                                                                                                    |
| Architecture                                                                       | `architecture.md` and component diagram                                       | One process, dependency directions, storage and request flow are explained                                                                         |
| UML diagrams                                                                       | `uml/*.puml` plus exported diagrams                                           | Diagrams agree with final implementation; the assignment does not prescribe diagram types or count                                                 |
| Prompts or AI-assisted instructions used during development                        | `ai/prompts.md`, linked to changes                                            | Actual prompts and response outcomes are recorded; planned examples are not presented as used prompts                                              |
| At least seven design patterns, named, located and justified                       | `patterns.md`                                                                 | Each pattern links to final classes and explains its participants, purpose and tradeoff                                                            |
| Refactor after generation                                                          | Initial implementation tag, later refactoring commits and `refactoring.md`    | Working before/after code is preserved; actual changes and maintainability benefits are documented                                                 |
| Explain final request-to-response code flow                                        | `architecture.md`, sequence diagram and video                                 | Explain button click through command, domain, state, notification and screen update                                                                |
| Include unit tests AND acceptance tests for full credit                            | JUnit suites, `testing.md`, executed acceptance checklist                     | Both test types are included, with recorded outcomes and reproduction instructions                                                                 |
| GitHub source links and setup instructions                                         | Root `README.md`                                                              | Repository link, prerequisites, commands, save path, tests and troubleshooting are present                                                         |
| Short before/after refactoring summary                                             | `refactoring.md`                                                              | Concrete before, after and benefit; no invented improvements                                                                                       |
| Demonstrate running application, decisions, patterns and refactored implementation | Part 1 video segment                                                          | Visible application demonstration and readable code walkthrough                                                                                    |
| Video timing and final submission                                                  | `submission-checklist.md`, `video-outline.md`                                 | Plan a 7–9 minute Part 1 segment; final combined recording has labeled Part 1 and Part 2 segments, each under 10 minutes, total at most 20 minutes |

The Part 1 paragraph says 5–10 minutes; the final submission paragraph says under 10 minutes. A 7–9 minute segment satisfies both. The final assignment requires ONE video containing both segments. Part 2 must be a different application unrelated to BytePets; distributed services, public API calls, a custom REST API and Kafka/RabbitMQ apply to Part 2 only. They are outside this plan.

No rubric weights, deadline, required Java version, required UML types, coverage percentage, database, installer, executable JAR format or required GUI toolkit are specified in this document. Those should not be represented as professor requirements.

## 2. Product scope and proposed behavior

User-selected features and tools: Oshawott or Kirby, custom nickname, hunger/happiness/energy/coins, feed/play/sleep, moods, accessories, undo, local save/load, simple attractive UI; Java, IntelliJ IDEA, JavaFX, Maven, JUnit 5, PlantUML and GitHub. These choices are not imposed by the professor.

Recommended scope: one local player, one current pet, one adoption screen, one pet screen, one save slot, two play activities, three moods, two accessories and one-level undo. No login, network features, pet collection, breeding, real-time decay, background timer, death, inventory management, redo. A new adoption replaces the current pet and clears undo after confirmation; it does not overwrite the disk save until Save is selected.

Use action-driven changes so tests and demonstrations are predictable. Sleep is an immediate action with a result message; it does not create a timed sleeping state. Moods are Hungry, Tired and Happy, where Happy is the normal mood rather than a separate threshold on the happiness meter. Every successful domain action recomputes mood.

### Approved numeric rules — user-approved design, not professor requirements

Hunger is a need meter: 0 means full and 100 means very hungry. Happiness and energy use 0–100, with higher being better. Coins are nonnegative integers. Clamp meters after updates; never allow coins to become negative. Use integers throughout.

| Character | Hunger | Happiness | Energy | Coins | Personality and response flavor                                    |
| --------- | -----: | --------: | -----: | ----: | ------------------------------------------------------------------ |
| Oshawott  |     35 |        60 |     75 |    20 | Earnest and energetic; enthusiastic about training and gentle play |
| Kirby     |     50 |        80 |     60 |    20 | Cheerful and food-loving; delighted by snacks and gentle play      |

| Action                 | Preconditions                               | Effects                                                               |
| ---------------------- | ------------------------------------------- | --------------------------------------------------------------------- |
| Feed                   | At least 5 coins                            | Coins −5, hunger −25, happiness +5                                    |
| Training               | Mood permits play; enough energy            | Energy −20, hunger +15, happiness +20, coins +6                       |
| Gentle play            | Mood permits play; enough energy            | Energy −5, hunger +5, happiness +5, coins +2                          |
| Sleep/rest             | Energy below 100                            | Energy +30, hunger +10                                                |
| Equip/remove accessory | Accessory selection changes                 | Appearance and description change; no cost or stat effect             |
| Undo                   | A previous successful mutation is available | Restore its complete prior model state, clear undo availability       |
| Save                   | A pet exists                                | Persist the current model; no coin/stat changes and no new undo entry |
| Load                   | A valid save exists                         | Replace the current model, recompute mood, clear undo                 |

State precedence: energy at or below 20 → Tired; otherwise hunger at or above 70 → Hungry; otherwise Happy. Tired blocks all play. Hungry permits gentle play but blocks Training. Happy permits both activities. Each State implementation owns its permission rule and response tone; the resolver only chooses the state. Always check the chosen activity's energy requirement too. Feeding, equipping and saving remain available in every mood. Rest remains available when energy is below 100, so a player can recover enough energy to earn coins through gentle play. Failed actions change nothing and preserve the existing undo snapshot.

Character differences include starting stats, personalized messages and exactly one small bonus each: Oshawott earns +1 coin from successful Training (7 instead of 6); Kirby reduces hunger by 5 extra points when fed (30 instead of 25). All other rules stay shared. Apply the bonus once inside the action before clamping and notification, never in the UI. Keep the two type checks in focused domain methods using PetType; no bonus interface or extra inheritance hierarchy is needed. Display the bonus on the adoption screen. Sample nicknames accept trimmed text of 1–20 characters; blank or longer values show a validation message. Unicode nicknames are allowed. Repeated unchanged accessory selection is a no-op and does not replace undo history.

Recovery guarantee (required by the user's revision): rest is free and allowed at any hunger whenever energy is below 100. Gentle play is allowed at any hunger when energy is above 20, earns coins even at maximum happiness, and is never blocked just because hunger is 100. No happiness threshold blocks actions. From energy 0 / hunger 100 / coins 0: rest four times to reach energy 100; gentle play five times to reach energy 75 and coins 10; feed twice to reach hunger 50 (Oshawott) or 40 (Kirby), coins 0. The pet is now Happy and can Train. This same bounded path works from any valid initial state: rest to full energy, play gently five times, feed twice. Initial coins only help; hunger is capped at 100. Recovery requires no Undo, Load or new adoption. These values are checked design reasoning, not executed application tests.

Accessories: Hat and Bow can be independently equipped and stacked visually. Each may appear only once, in a fixed rendering order. Both are free to keep the coin economy and undo easy to explain. Coins pay for food and are earned from play.

UI: show labeled meters with numbers, coin count, nickname, character art, mood and last-action message. Provide Feed, Sleep, activity selection with Play, accessory toggles, Undo, Save, Load and New Pet. Explain blocked actions in text, using more than color alone. Use static local assets and a small cohesive palette. Record asset source, author and license/permission in `assets.md`; do not assume a search result is reusable. Character names do not establish permission to redistribute someone else's art. Simple original representations/placeholders can be used during development.

## 3. Requirements and use cases

Functional requirements:

| ID    | Requirement                                          | Main acceptance evidence                                                  |
| ----- | ---------------------------------------------------- | ------------------------------------------------------------------------- |
| FR-01 | Adopt either character with a validated nickname     | Both characters show their expected initial values and name               |
| FR-02 | Display stats, coins, mood and personalized feedback | Display agrees with the model after each change                           |
| FR-03 | Feed, play using two activities, and rest            | Each valid action applies its specified effects                           |
| FR-04 | Apply mood-specific play permissions                 | Threshold and combined-threshold cases follow precedence                  |
| FR-05 | Equip/remove Hat and Bow                             | Base, single and combined appearance work without changing stats          |
| FR-06 | Undo the latest successful domain action             | Stats, accessories, character identity and prior message restore together |
| FR-07 | Save/load one pet locally                            | Round trip preserves values across application restart                    |
| FR-08 | Handle invalid actions and save failures             | No crash, partial replacement, accidental coin loss or lost undo          |
| FR-09 | Start a new pet with replacement confirmation        | Cancel preserves the active pet; confirm clears undo                      |

Character bonuses and the bounded recovery path above are user-required gameplay acceptance criteria under FR-03/FR-08; test both characters.

Recommended quality requirements: keep domain code independent of JavaFX and file I/O; use deterministic rules; keep the app responsive; provide clear errors; run locally without network access after dependencies are obtained; reproduce builds/tests from a clean checkout; use no external services or unnecessary libraries.

Actor: local player. Use-case specification format: ID, goal, preconditions, trigger, main flow, alternate/failure flow, postconditions and linked requirements/tests.

| Use case        | Main flow                                                                             | Alternate/failure flow                                                               |
| --------------- | ------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------ |
| UC-01 Adopt     | Choose type, enter nickname, validate, create and show pet                            | Invalid name leaves selection screen open; replacement canceled leaves pet unchanged |
| UC-02 Feed      | Click Feed, validate cost, snapshot, mutate, resolve mood, notify                     | Insufficient coins shows reason and changes nothing                                  |
| UC-03 Play      | Select activity, validate mood/energy, snapshot, apply activity, resolve mood, notify | Mood block or insufficient energy preserves model and undo                           |
| UC-04 Rest      | Validate, snapshot, restore energy, resolve mood, notify                              | At full energy, report no change and retain undo                                     |
| UC-05 Customize | Toggle accessory, snapshot and update selection, rebuild decorated appearance, notify | Duplicate/no-op selection leaves history unchanged                                   |
| UC-06 Undo      | Restore saved snapshot, resolve mood, notify, disable Undo                            | Empty history reports unavailable                                                    |
| UC-07 Save      | Write validated current data to the documented save slot                              | Write failure reports error and keeps the previous save usable                       |
| UC-08 Load      | Read, parse and validate all data, then replace active model and notify               | Missing, corrupt, unsupported or invalid save leaves active pet and undo untouched   |

## 4. Monolithic architecture and class outline

One Maven project and one JavaFX application, one process and one deployable application artifact. Packages separate responsibilities inside that application; they are not microservices. No Spring, DI container, database, message broker, Lombok or mocking framework is needed.

Dependency direction: `ui → application → domain`. Persistence is called by the application layer; it maps a plain saved-data representation to/from the domain. Domain never imports JavaFX or persistence. A composition root constructs objects explicitly. Start with one concrete save repository; add an interface only if a real need appears.

```text
src/main/java/bytepets/
  BytePetsApp                       # JavaFX entry point and object wiring
  ui/
    AdoptionView, PetView, PetController
  application/
    PetSession                      # active pet, listeners, action/load boundary
    CommandManager                  # execute, one-level history, undo
    command/
      PetCommand
      FeedCommand, PlayCommand, SleepCommand, EquipAccessoryCommand
  domain/
    Pet, PetType, PetMemento, ActionResult, AccessoryType
    factory/
      PetCreator, OshawottCreator, KirbyCreator
    state/
      PetState, HappyState, HungryState, TiredState, MoodResolver
    play/
      PlayStrategy, TrainingStrategy, GentlePlayStrategy
    appearance/
      PetAppearance, BaseAppearance, AccessoryDecorator
      HatDecorator, BowDecorator
    observer/
      PetListener
  persistence/
    PetSaveRepository
src/main/resources/bytepets/         # CSS and attributed local assets
src/test/java/bytepets/              # domain units and application acceptance tests
```

Names and grouping are proposals, not a requirement to create every class in advance. Use small enum values and plain values where an object hierarchy adds no behavior. `Pet` owns identity, nickname, meters, coins, accessory choices and last successful action message; it prevents invalid values. `ActionResult` carries success/failure and feedback, avoiding string-based control flow. The session owns the Observer boundary. A controller only maps UI events to application calls and renders results.

Proposed persistence: standard Java `Properties`, format version `1`, a fixed file under `user.home/.bytepets/pet.properties`, with path override in tests. Save type, nickname, stats, coins, accessories and successful-action message. Mood and decorated objects are derived, not serialized. No Java object serialization. Parse and validate all required keys, enum values and numeric bounds before replacing the model. Write to a sibling temporary file and replace the save; use atomic replacement where supported and document fallback behavior. No undo history on disk. Explicit Save/Load only; no autosave or offline time simulation.

Keep delivery simple: one Maven/JavaFX desktop application with a documented JDK prerequisite and exact build, test and Maven launch commands. Verify a fresh checkout with `mvn clean test` and `mvn javafx:run` outside IntelliJ. The assignment requires one deployable monolithic system but does not specify an installer or packaging format; do not add custom launchers, distribution ZIPs, bundled runtimes or native installers. All application components run together in one local process.

## 5. Seven design patterns: implementation and justification

| Pattern        | Participants and intended implementation                                                                                                                                   | Why it fits and how to demonstrate it                                                                                                                                                                                                                                        |
| -------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Factory Method | Abstract `PetCreator.adopt(name)` calls protected abstract `createPet(name)`; `OshawottCreator` and `KirbyCreator` override creation and supply type-specific defaults     | Adoption follows a common workflow with varying constructed pet configuration. Show the inherited workflow invoking an overridden factory method. A single static switch named Factory would only demonstrate a simple factory                                               |
| State          | `Pet` has a `PetState`; concrete states implement play permission and state-specific feedback. `MoodResolver` selects one using documented precedence                      | Mood changes behavior, rather than only changing a label. Demo identical Training request allowed in Happy and rejected in Hungry/Tired                                                                                                                                      |
| Strategy       | `PlayCommand` receives a `PlayStrategy`; Training and Gentle Play implement common activity operations/requirements                                                        | Player can switch algorithms without a growing activity switch in the controller. State checks permission; Strategy defines activity effects, keeping the responsibilities separate                                                                                          |
| Observer       | `PetSession` supports add/remove `PetListener`; controller subscribes once; publish one notification after completed successful mutation, undo, adoption or load           | Screen follows application changes automatically. Use a detached display snapshot/value object if useful so listeners cannot mutate the pet. Keep callbacks on the JavaFX thread, since actions are synchronous                                                              |
| Decorator      | `PetAppearance` is implemented by `BaseAppearance`; an abstract `AccessoryDecorator` wraps another appearance; Hat/Bow delegate and append their description/visual layers | Supports combined accessories while retaining the same interface. Decorating only a string or toggling flags without recursive wrappers would be weak evidence. Persist accessory IDs and rebuild the wrapper chain in fixed order; do not decorate the mutable `Pet` itself |
| Command        | `PetCommand` encapsulates an action with its target and arguments; `CommandManager` runs Feed, Play, Sleep and Equip commands                                              | Routes user actions through one execution/history path, making undo consistent. UI never modifies pet stats directly. Save/Load are session operations; forcing every button into a command is unnecessary                                                                   |
| Memento        | `Pet` creates/restores an immutable `PetMemento`; manager is caretaker and stores one prior snapshot without editing its fields                                            | Restores complete state without writing separate inverse math for clamping, state changes or accessories. A defensive copy of accessory choices prevents later mutation of saved history                                                                                     |

Factory Method can produce configured `Pet` instances without two behaviorless Pet subclasses. The important polymorphism is in the creator's overridden factory method. Character-specific feedback can be selected by `PetType` in one focused method rather than creating a second inheritance hierarchy.

Command/Memento ordering: validate the action → capture candidate prior state → execute → if successfully changed, install prior state as undo → resolve mood → publish one update. Validation failures and no-ops do not overwrite history. Undo restores the snapshot and recomputes derived state/appearance before notifying. Execute mutations synchronously, with validation before mutation, to avoid partial actions. Loading/adopting successfully clears undo because it establishes a new session baseline. Failed load leaves undo intact.

Request-to-response example: Play button → controller selects Training strategy → session submits PlayCommand → command validates the current State and energy → manager captures memento → strategy effects update Pet → mood is recomputed → snapshot becomes available for Undo → session notifies listener → controller redraws stats, mood, decorated appearance and message. Failure feedback returns via ActionResult without publishing a false state-change event.

Tradeoff to explain: seven required patterns introduce more types than this small game would otherwise need. Keep each pattern focused on one real variation and explain which extra abstractions would be omitted without the course requirement.

## 6. UML plan

The assignment requires UML without naming diagram types. The user prioritizes the four types covered in class. For remaining implementation, the developer will supply and approve these diagrams as design specifications before Codex implements the relevant features. Keep one concise diagram of each type, plus one architecture diagram:

1. **Use Case:** player and the core user goals; details and failure flows live in the use-case table rather than on the diagram.
2. **Class:** the seven patterns' key participants and relationships in one grouped view. Omit getters, exhaustive fields and incidental UI classes; the pattern table supplies justifications.
3. **Activity:** one action flow: choose action → validate → reject without mutation or capture snapshot/apply effects → resolve mood → notify/display. Include retry/recovery, rather than diagramming every action separately.
4. **Sequence:** one Training request with success and rejection alternatives, then Undo; show Command, Strategy, State, Memento and Observer interaction without duplicating all activity-flow detail.
5. **Architecture:** one component/package view showing UI, application, domain and persistence inside a single process, with the save file outside that process.

Use PlantUML and export readable SVG/PNG alongside the sources. Read the approved diagram sources before feature implementation, then maintain them as code evolves and after refactoring. Resolve substantive design changes with the developer before dependent implementation. Keep mood precedence in the rules table/text; no separate State diagram or second Class diagram is planned. Link diagrams from the architecture/pattern documents instead of repeating explanations. Do not present later-maintained diagrams as evidence that UML preceded the already completed Steps 1–4.

## 7. Verification plan

For remaining features, the developer supplies and approves acceptance criteria together with the relevant requirements, use cases, architecture and UML. Read those criteria before implementation and derive tests from their observable expected outcomes; the scenarios below remain the baseline, not a replacement for that checkpoint. Record actual results separately from expected behavior.

Use JUnit 5 without a mocking library. Domain and application tests do not start JavaFX. `mvn test` will run both unit tests and application acceptance tests, with test names/folders clearly distinguishing them. Manual GUI acceptance complements those tests and is committed with actual observed results. No numeric coverage target is specified; prioritize behavior and boundaries.

| Unit area           | Important assertions                                                                                                                                                                          |
| ------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Creation/validation | Each creator supplies correct defaults; Oshawott Training awards 7 coins and Kirby Feed removes 30 hunger; other actions retain base effects; invalid names rejected; trimmed names preserved |
| Stats/actions       | Exact deltas; clamp at 0/100; exact energy/cost boundary succeeds; insufficient resources leave all state unchanged                                                                           |
| State               | Energy 20/21, hunger 69/70; Tired wins when both thresholds hold; play permissions differ                                                                                                     |
| Strategy            | Both activities have specified effects and resource requirements                                                                                                                              |
| Observer            | Exactly one event per successful change; none for failures/no-ops; unsubscribe works                                                                                                          |
| Decorator           | Base/Hat/Bow/both, delegation order, no duplicates; removals rebuild correctly                                                                                                                |
| Memento/Command     | Feed, play, rest and accessory undo restore full state; immutable snapshot; failed/no-op command retains previous undo; second undo unavailable                                               |
| Persistence         | Round trip all saved fields, invalid/missing/version-unsupported data, temporary directory isolation, load failure leaves session/undo intact                                                 |

Acceptance scenarios operate at `PetSession` with real commands and temporary local saves. They should assert user-visible outcomes across components, not repeat isolated method tests:

- Adopt each character and verify its nickname/defaults through the displayed/session view.
- Feed → play → rest, checking coins, mood and feedback after the sequence.
- Cross into Hungry/Tired, observe blocked Training, recover and successfully play again.
- For each character, start at energy 0 / hunger 100 / coins 0; follow the documented rest/gentle-play/feed recovery path and reach a playable, fed state without Undo/Load/replacement. Assert no intermediate action is blocked unexpectedly.
- Verify each character bonus applies exactly once, survives save/load via PetType and is fully reversed by Undo.
- Equip Hat and Bow, remove one, then undo and see the prior combination.
- Save a customized pet, create a fresh session, load it and compare all fields.
- Undo an action that caused a mood transition; confirm mood and display return to the previous state.
- Attempt a failed action after a successful one; Undo still reverses the successful action.
- Missing/corrupt save and canceled new adoption do not destroy current progress.

Manual GUI acceptance: launch outside the IDE; run all core flows for both characters; confirm labels/meters, keyboard access, error messages, local assets, restart/load, Undo enabled state and readable layout at the intended window size. Record scenario ID, version/commit, date, expected, actual and pass/fail in `testing.md`. Record unexecuted checks as pending, never as passed. Include a real write-error demonstration only if practical and reproducible; do not rely on OS-specific permission assumptions in automated tests.

## 8. Documentation maintained with development

Proposed final structure:

```text
README.md                         purpose, GitHub URL, prerequisites, build/run/test
docs/
  assignment/CS_2026_Final.docx    local reference only; ignored by Git
  PART1_PLAN.md                   this approved/revised plan
  requirements.md                context, scope, FR IDs, quality goals
  use-cases.md                   detailed flows and alternatives
  architecture.md                one-process design, dependencies, end-to-end flow
  patterns.md                    seven pattern mappings, links and tradeoffs
  testing.md                     automated commands and actual acceptance results
  refactoring.md                 real before/after examples, tags and benefits
  assets.md                      attribution and redistribution information
  submission-checklist.md        requirement → artifact → verified status
  video-outline.md               timed Part 1 narration and demonstration
  ai/prompts.md                  verbatim actual prompts with outcomes
  uml/                           PlantUML source and rendered diagrams
```

For each remaining feature: record the actual AI prompt → read the developer-supplied and approved requirements, use cases, architecture, UML and acceptance criteria → resolve gaps/conflicts before dependent coding → implement and test against those specifications → synchronize diagrams and pattern mappings → record actual results → commit. Record the relevant approved artifact paths/revisions in the affected document so future work uses the same design. Keep these documents concise and link across them instead of repeating the same text. Final line-number/code links must be added against real final code, not predicted now. Preserve existing prompt entries and the actual sequence of completed work; apply this workflow prospectively.

Prompt log format: actual prompt text, a brief purpose and significant outcomes only. Record meaningful follow-ups as they occur, including changes or rejected suggestions that affected the design. Do not require tool/model metadata, timestamps, commit mappings, full transcripts or repeated test reports. Do not invent prompts or store secrets.

## 9. GitHub and refactoring evidence

The Git repository contains the approved planning and build-baseline commits and has an origin remote for BytePets. The root `.gitignore` excludes the professor's original `docs/assignment/CS_2026_Final.docx` (local reference only), generated build files, IDE files and local saves. Before the first public push, verify the assignment is untracked and absent from history; ignoring alone would not remove an already tracked file. The configured origin is https://github.com/Umar-Azizadah/BytePets; its presence does not by itself prove changes have been pushed. Do not commit `target/`, IDE workspace data, local saves or credentials. Commit Maven build metadata, sources, test fixtures and documentation. A Maven wrapper is optional convenience, not a new runtime dependency.

Recommended chronological commits:

1. `docs: record approved Part 1 scope and requirements`
2. `build: configure Maven JavaFX and JUnit`
3. `feat: add pet adoption and domain rules`
4. `feat: add mood states and play strategies`
5. `feat: add commands undo and session notifications`
6. `feat: add appearance decorators and local persistence`
7. `feat: complete JavaFX pet interface`
8. `test: complete initial unit and acceptance checks`
9. Tag the first complete, working generated implementation `part1-initial` and push the tag.
10. Make focused refactoring commits with documentation and passing tests, then tag final verified code `part1-final`.

Commits can include their feature tests and docs rather than postponing them until step 8. The initial tag must precede actual refactoring. Preserve it; do not squash/rebase away the before/after evidence. Initial work should be sound, not deliberately made poor to manufacture a refactor. Choose improvements after inspecting real generated code. Possible candidates, only if warranted: extract repeated validation, move UI rule logic into domain, unify duplicated action handling, or separate save parsing from session replacement. Preserve visible behavior and use regression tests to demonstrate that. A semantic change or bug fix must be identified separately.

After the initial AI-generated implementation is complete, the developer will review the source code, identify areas for improvement, and determine which components require refactoring.

The initial implementation will be preserved to demonstrate meaningful before-and-after improvements. All refactoring changes, design benefits, and verification results will be documented in refactoring.md.

Each refactoring entry: original issue → before commit/file → after commit/file → reason → behavior impact → relevant test evidence. `git diff part1-initial..part1-final` supports the explanation; tags alone do not explain the changes.

## 10. Development roadmap and approval gates

Progress as of December 11, 2026: Steps 1–4 complete. Step 4 added Factory Method adoption, validated Pet identity/stats, feeding with Kirby's bonus, free sleep, clamping and failure results that preserve pet data. Maven verification passed with 53 tests and no failures/errors/skips; see `testing.md`. The next action is the developer design checkpoint before Step 5 (State/Strategy play and Oshawott's Training bonus). Commands/undo, persistence, accessories, UI integration and application acceptance remain scheduled later. Completed setup checks are retained in `testing.md` and `setup.md`. No `part1-initial` tag yet; the complete application must exist first.

**Design checkpoint — after Step 4, before Step 5 and each remaining feature:** the developer provides and approves the relevant requirements, use cases, architecture, UML and acceptance criteria. Codex reads those artifacts before coding, records their paths/revisions in the affected documentation, and identifies any missing or conflicting specifications for the developer to resolve. One approved design may cover several roadmap steps; do not request the same approval again. The checkpoint is not yet recorded as satisfied for the remaining implementation. This is the developer's workflow requirement, not an additional professor requirement.

1. Incorporate the accepted plan revisions and repository guidance. Then proceed to setup and implementation using the revised scope.
2. Establish repository and short baseline docs. Check target machine, JDK and IntelliJ installation; select compatible supported Java/JavaFX/plugin versions at that time.
3. Guided JavaFX setup: configure IntelliJ Project SDK and Maven runner JDK consistently; create the Maven project; add version-pinned JavaFX controls, JavaFX Maven plugin and JUnit 5 plus appropriate test plugin; import/reload Maven; run a minimal window through Maven and IntelliJ; document exact working commands. Prefer a non-modular project initially (no `module-info.java`) and programmatic layouts plus CSS to avoid FXML/controller wiring overhead. Maven should manage JavaFX rather than a manually downloaded SDK. Verify current setup documentation when doing this stage.
4. Build adoption and invariant-enforcing Pet rules with unit tests. Populate requirement/use-case docs with actual behavior.
5. After the design checkpoint, implement State and Strategy from the relevant approved specifications and Class/Activity diagrams; add threshold and acceptance-criteria tests and maintain those diagrams.
6. Reference the approved Class/Sequence diagrams and action/undo specifications before adding Command/Memento and Observer; verify failure/no-op/undo behavior and notification order, then synchronize diagrams.
7. Follow the approved accessory/persistence design and acceptance criteria to add Decorator and local save/load, including invalid-save handling and round trips; maintain the relevant diagrams.
8. Follow the approved use cases, interaction flows and architecture to build and polish the two-screen UI with local assets. Wire it to application operations, not direct model mutation; keep diagrams current.
9. Run integrated acceptance flows against the approved criteria; verify build/run outside IntelliJ; reconcile pattern mappings and UML with the implemented design. Capture `part1-initial` only when this first complete version works.
10. The developer inspects the actual code and selects justified refactoring. Resolve substantive design changes before implementation; preserve before/after commits, rerun affected tests, update diagrams/architecture and explain the final request flow.
11. Synchronize final diagrams/docs; run final build/unit/acceptance checks; verify the documented Maven build/run from a fresh checkout; tag `part1-final`.
12. Rehearse and record the 7–9 minute Part 1 segment. Keep material ready to combine with the separately developed Part 2 segment into the required final video.

Overall plan approval establishes scope; the developer's approved design artifacts now guide the remaining implementation through the checkpoint above. Once the relevant specifications are supplied and approved, continue ordinary implementation within them without repeatedly seeking the same approval. Maintain diagrams throughout development and after refactoring. Do not restart completed steps, rewrite existing prompt logs or imply that the new workflow was used before it was introduced.

## 11. Submission checklist and video outline

Application and submission checks below are pending. Planning revisions, the prompt log, root guidance and assignment ignore rule are in place.

- [ ] Complete runnable monolithic BytePets application, with documented JDK prerequisites and Maven build/run instructions.
- [ ] Context, scope, functional/quality requirements and detailed use cases.
- [ ] Architecture and final request-to-response explanation.
- [ ] Readable final UML sources and exported diagrams.
- [ ] Seven authentic patterns, each named, located and justified against final code.
- [ ] Unit AND acceptance tests included, executed and documented.
- [ ] Actual AI prompts recorded with purpose and significant outcomes.
- [ ] Initial implementation preserved; subsequent refactoring and benefits shown.
- [ ] GitHub source URL works for the grader; setup succeeds from clean checkout.
- [ ] Fresh-checkout Maven launch and local persistence verified outside IntelliJ.
- [ ] Assets documented; no secrets, machine-specific files or professor assignment document in public Git history.
- [ ] Part 1 video demonstrates application and explains implementation/refactoring in 5 to under 10 minutes.
- [ ] At whole-project submission: one video with clearly labeled Part 1 and Part 2, each under 10 minutes, total at most 20 minutes; include separate Part 2 source/setup/docs. Part 2 remains out of scope here.

Suggested Part 1 segment (8 minutes 40 seconds):

| Time      | Show and explain                                                                                                                                         |
| --------- | -------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 0:00–0:35 | Context, player goal and bounded scope                                                                                                                   |
| 0:35–2:10 | Adopt, feed, activity, mood restriction/recovery, accessories, undo, save/restart/load; use prepared values rather than long repetitive clicks           |
| 2:10–2:50 | One-process architecture and package dependencies                                                                                                        |
| 2:50–5:40 | Seven patterns with focused code views; trace one Play request through Strategy, State, Command, Memento and Observer, then show creators and decoration |
| 5:40–6:50 | Actual before/after refactoring diff, benefits and final flow                                                                                            |
| 6:50–7:40 | Unit and acceptance tests, key edge cases and results                                                                                                    |
| 7:40–8:40 | Maven setup/run, documentation and actual AI use; leave timing buffer                                                                                    |

Explain why each abstraction exists, not just its name. Prepare readable code tabs, terminal commands, a clean save and a rehearsal script. Review the recording for readable text and audible narration. Do not claim a test or deployment succeeded unless its execution was observed.
