# Actual AI prompt log

This log records actual instructions, not hypothetical examples. Add code-generation, debugging and refactoring prompts as development occurs.

## P-001 — Part 1 planning

**Purpose:** Plan Part 1 against the assignment before application implementation.

**Significant outcomes:** Created the Part 1 plan. The user accepted the overall plan with the revisions recorded in P-002. No application implementation began during planning.

Verbatim user planning request (file-reference metadata omitted; project request preserved):

```text
I am working on Part 1 (Monolithic Application) of my CS3560 Object-Oriented Programming final project. Read the attached final project instructions (also can be found in docs/assignment/) carefully and ensure our project satisfies every requirement (let me know if theres any changes we should add).



My project is called **BytePets**, a simple virtual pet simulator where users can adopt either Oshawott from pokemon or Kirby. Each character has different personalities, starting statistics, and responses to actions.



Core features:

- Character selection and custom nickname
- Hunger, happiness, energy, and coins
- Feeding, playing, and sleeping
- Different moods and behavioral states
- Accessory customization
- Undo functionality
- Local saving and loading
- A visually appealing but simple UI

I plan to implement these seven design patterns:

- Factory Method — Character creation
- State — Character moods and behavior
- Strategy — Different play activities
- Observer — Automatic UI updates
- Decorator — Character accessories
- Command — User actions
- Memento — Undo functionality

I will use Java, IntelliJ IDEA, JavaFX, Maven, JUnit 5, PlantUML, and GitHub. I have never configured JavaFX before, so guide me through setting it up when we reach that stage.



Before implementing anything, help me plan:

- Project scope, requirements, and use cases.
- Monolithic architecture and package/class structure.
- Implementation and justification of all seven design patterns.
- UML diagrams required to explain the application.
- Unit and acceptance testing.
- Documentation structure covering every assignment requirement, including recording actual AI prompts.
- A GitHub commit strategy that preserves the initial implementation and subsequent refactoring.
- A step-by-step development roadmap.
- Final submission checklist and video demonstration plan.

Keep the project simple, maintainable, and appropriate for an undergraduate OOP course. Avoid overengineering and unnecessary dependencies. I want to understand the implementation well enough to explain everything during my final video.



Maintain documentation throughout development rather than leaving it until the end. Clearly distinguish the professor's requirements from your recommendations.



For now, focus exclusively on planning Part 1. Do not begin implementation until I approve the plan.
```

For future entries record only the actual prompt, its purpose and significant outcomes.

## P-002 — Simplify the approved plan

**Purpose:** Apply the user's scope, gameplay, UML, logging and repository revisions before proceeding.

**Actual prompt:**

```text
The plan looks good overall. Make the following minor revisions before proceeding:

- Reduce the play strategies to two (Training and gentle play)
- Give Oshawott and Kirby one small character-specific gameplay bonus each (simple).
- Ensure gameplay rules allow the player to recover from low energy, high hunger, and insufficient coins without getting stuck.
- Prioritize the four UML diagrams covered in class: Use Case, Class, Activity, and Sequence diagrams. Keep the architecture diagram to demonstrate the monolithic architecture.&#x20;
- Keep UML diagrams and documentation concise without unnecessary duplication.
- Simplify AI prompt logging, Just record actual prompts, their purpose, and significant outcomes.
- Avoid unnecessary deployment packaging or custom installers.
- Create a concise root-level AGENTS.md.
- Exclude the professor's original assignment document from public GitHub. (gitignore)

Keep all seven design patterns, unit and acceptance tests, refactoring evidence, and every explicit professor requirement. Prioritize simplicity and maintainability over additional features.
```

**Significant outcomes:** Revised the plan to two activities, Oshawott's +1 Training coin and Kirby's extra 5 hunger reduction on Feed, with an explicit recovery path. Prioritized the four class-covered UML types plus architecture, removed additional packaging work and simplified this log. Added root `AGENTS.md` and an assignment-specific `.gitignore`; the assignment is untracked. No application code or build configuration was added during this revision.

## P-003 — Establish documentation and JavaFX build baseline

**Purpose:** Begin approved roadmap Steps 2–3, configure the development environment and verify a basic window before gameplay implementation.

**Actual prompt:**

```text
The Part 1 plan is approved. Follow AGENTS.md and begin Steps 2–3 of Section 10 in docs/PART1_PLAN.md. Establish the baseline documentation and configure Maven, JavaFX and JUnit 5. Guide me through IntelliJ and Windows setup. Verify a basic JavaFX window launches before proceeding to gameplay implementation.
```

**Significant outcomes:** Added baseline documentation, Windows/IntelliJ setup guidance, a pinned Maven build and standard Maven wrapper, a JavaFX setup window with CSS and a JUnit 5 resource check. The wrapper build passed with 1 test and no failures. Windows reported the running setup window, but Computer Use was stopped with Escape before visual/button/close verification or IntelliJ import/run verification was completed. Gameplay implementation has not begun. This entry was added retrospectively after the user identified its omission; it was not recorded during the original setup turn.

## P-004 — Correct the missing prompt entry

**Purpose:** Identify and repair the omission from the actual prompt log.

**Actual prompt:**

```text
Why did my last prompt not go into the prompts.md?
```

**Significant outcomes:** Acknowledged the missed logging step and added P-003 with its actual results and outstanding checks. Future task prompts should be recorded when work begins, with significant outcomes updated before the turn ends when possible.

## P-005 — Complete the next unfinished roadmap step

**Purpose:** Resume at the first unfinished roadmap item, maintain documentation and verify the work before advancing.

**Actual prompt:**

```text
Proceed with the next unfinished step in the PART1_PLAN.md roadmap. Follow the established project instructions, maintain documentation, and verify the implementation with relevant tests.
```

**Significant outcomes:** Completed the unfinished Step 3 setup gate. The offline wrapper clean build and IntelliJ Maven test each passed with 1 JUnit test and no failures/errors. Loaded the project through Maven and corrected IntelliJ's inherited Java 27 SDK to the installed Temurin 25; confirmed importer/runner inheritance and wrapper selection. Visually verified the terminal-launched window and its successful shutdown, then launched a fresh window from IntelliJ, clicked Check setup, observed the changed message and closed it with BUILD SUCCESS. Updated setup instructions, verification results and roadmap status; Step 4 is next. No gameplay code or premature initial-implementation tag was added.

## P-006 — Implement adoption and core Pet rules

**Purpose:** Complete roadmap Step 4 with domain-level adoption, invariant-enforcing pet rules and unit tests, while maintaining the affected documentation.

**Actual prompt:**

```text
Proceed with Step 4: implement pet adoption and the core Pet rules with unit tests. Follow AGENTS.md and the approved plan, maintain documentation
```

**Significant outcomes:** Implemented Factory Method adoption for both characters, a JavaFX-independent Pet with validated immutable identity/private stats, feeding with Kirby's bonus, free sleep, clamping, personalized responses and failure results that preserve all pet data. Added domain unit tests; `.\mvnw.cmd -o -B test` passed with 53 total cases and no failures/errors/skips. Updated the affected requirement, use-case, architecture, pattern, testing and roadmap documentation. State/Strategy play and Oshawott's Training bonus remain Step 5; the UI remains the existing setup screen until Step 8. No new dependencies or premature initial-implementation tag were added.

## P-007 — Establish the developer's design checkpoint

**Purpose:** Make developer-supplied and approved design artifacts the specifications for remaining implementation without rewriting completed work or its history.

**Actual prompt:**

```text
Update PART1_PLAN.md, AGENTS.md, use-cases.md, and architecture.md to reflect a design-driven development workflow.

I, the developer, will provide and approve UML diagrams, requirements, use cases, architecture, and acceptance criteria as design specifications for the remaining implementation.

Codex should reference these artifacts before implementing features rather than treating them solely as documentation generated afterward.

Update the roadmap to reflect this design checkpoint. Continue maintaining the diagrams as the implementation evolves and after refactoring.

Preserve the actual development history and existing prompt logs. Do not modify application code or repeat completed implementation steps.
```

**Significant outcomes:** Updated the four requested documents to require reference to the developer's supplied and approved requirements, use cases, architecture, UML and acceptance criteria before remaining implementation. Added the design checkpoint before Step 5 and each remaining feature, retained Steps 1–4 as completed history, and required diagram maintenance during implementation and after refactoring. Existing approvals can cover multiple steps without repeated requests. This was a documentation-only change; application code and earlier prompt entries were preserved, and completed implementation/tests were not repeated.

## P-008 — Finalize the project design specifications

**Purpose:** Review the added design specifications, finalize the design checkpoint and simplify application documentation without starting Step 5.

**Actual prompt:**

```text
I added supplied design specifications, requirements, use cases, acceptance criteria, architecture, and UML diagrams to the project.

- Refer to these artifacts simply as the project's design specifications.
- Keep the documentation professional, concise, and focused on the application rather than the AI approval process.
- Use these specifications to guide the remaining implementation.
- Preserve the actual development history and existing AI prompt logs.
- Do not change gameplay rules, architecture, design patterns, or project scope.
- Do not regenerate the diagrams or modify application code.

Finalize the design checkpoint, but do not begin Step 5 yet.
```

**Significant outcomes:** Reviewed the requirements, use cases, acceptance criteria, architecture and five UML sources; finalized the design checkpoint and linked them as the project's design specifications. Simplified active workflow wording in the plan, AGENTS.md and related documentation while preserving the Steps 1–4 history. Checked local specification links and existing diagram structure without regeneration. Application/test files, diagram files and all earlier prompt entries were preserved. No application tests were rerun and Step 5 did not begin.

## P-009 — Implement State and Strategy

**Purpose:** Complete Step 5 from the project design specifications, with mood/play tests and synchronized documentation/UML.

**Actual prompt:**

```text
Proceed with Step 5: implement State and Strategy using the project's design specifications. Follow AGENTS.md, add relevant tests, and maintain the documentation, UML diagrams, and actual prompt log.
```

**Significant outcomes:** Implemented Happy/Hungry/Tired State behavior, MoodResolver, Training/Gentle Play Strategies and immutable PlayEffects. Pet now validates and applies play effects/bonuses, recomputes mood after successful actions and preserves data/message/State on rejection. Added integer-overflow protection for coin rewards. The Maven test run passed 99 cases with no failures/errors/skips, including the specified recovery path for both types. Updated the affected documentation and rendered/inspected Class, Activity, Sequence and architecture previews; Use Case goals remain unchanged. No application dependency was added. Session, commands, undo, accessories, persistence and gameplay UI remain later steps; Step 6 is next.

## P-010 — Implement Command, Memento and Observer

**Purpose:** Complete Step 6 using the project design specifications, with commands, one-level undo, session notifications and relevant tests; change documentation/UML only where needed.

**Actual prompt:**

```text
Proceed with Step 6: implement Command, Memento, and Observer using the project's design specifications. Follow AGENTS.md, add relevant tests, maintain the prompt log, and update documentation and UML only where needed.
```

**Significant outcomes:** Implemented Feed/Play/Sleep commands, immutable originator-bound PetMemento, one-slot CommandManager, PetSession adoption/replacement and read-only PetListener/PetViewData notifications. Failed/no-op actions retain prior history/message and emit no change event; Undo restores prior values/message and derives mood. The final Maven run passed 138 cases, including 15 real application acceptance cases, with no failures/errors/skips. Updated affected docs and only Class/Sequence UML sources/previews for concrete APIs and session-owned command construction; other diagrams stayed untouched. Accessory commands/snapshot extensions, Decorator and persistence remain Step 7; gameplay UI remains Step 8. No new dependency or initial-implementation tag was added.

## P-011 — Implement accessories, Decorator and local saves

**Purpose:** Complete Step 7 from the project design specifications, with accessory/history integration, decorated appearance, validated local persistence and relevant tests.

**Actual prompt:**

```text
Proceed with Step 7: implement accessories, Decorator, and local saving/loading using the project's design specifications. Follow AGENTS.md, add relevant tests, maintain the prompt log, and update documentation and UML only where needed.
```

**Significant outcomes:** Implemented free Hat/Bow commands, defensive accessory snapshots/views, recursive appearance decorators and version-1 UTF-8 Properties persistence. Save preserves history; validated Load resets it and publishes once; failed loads/writes preserve current progress and the prior save. Maven passed 195 cases, including 31 application acceptance cases, with no failures/errors/skips. Updated affected documentation and only Class/Sequence UML sources/previews for concrete APIs. No new dependencies; gameplay UI remains Step 8 and GUI/restart checks remain pending.

## P-012 — Implement the JavaFX UI

**Purpose:** Complete Step 8 with the specified two-screen presentation, supplied sprite animations and existing application operations.

**Actual prompt:**

```text
Proceed with Step 8 of PART1_PLAN.md.

Implement the JavaFX UI using the supplied UI design specifications in docs/ui-design.md, existing UML diagrams, requirements, use cases, and acceptance criteria.

Build the adoption screen and main pet screen with a minimal, polished, pastel pixel-art aesthetic. Use the supplied Oshawott and Kirby sprite sheets to implement simple idle, feeding, gentle play, training, hungry, tired, and sleeping animations.

Use JavaFX CSS, ImageView, Rectangle2D, and Timeline. Keep animations purely visual and separate from gameplay logic. Integrate the existing accessory decorators, commands, undo functionality, Observer notifications, and save/load operations.

Follow AGENTS.md. Preserve the existing gameplay rules, architecture, and seven design patterns. Avoid unnecessary dependencies, redundant verification, and scope expansion.

Maintain the prompt log and update only relevant documentation and UML diagrams. Use terminal commands for builds and tests rather than controlling IntelliJ.

Stop after completing Step 8.
```

**Significant outcomes:** Implemented the JavaFX adoption/pet screens, pastel CSS, supplied-sprite viewport/Timeline animations and decorated accessory layers. All input routes through PetSession; Observer callbacks redraw completed values; animations never change gameplay or block input. Final terminal Maven run passed 203 cases (six new JavaFX acceptance and two sprite-boundary cases) with no failures/errors/skips. Inspected rendered screens/clip previews and corrected adoption overflow and sleeping accessory anchors. Updated affected docs and only Class/Sequence UML sources/previews. Original artwork, gameplay/backend code and dependencies are unchanged. Asset source/license details remain unconfirmed. Stopped after Step 8; final manual/restart/fresh-checkout checks and initial tagging remain Step 9.

## P-013 — Verify and preserve the initial implementation

**Purpose:** Complete Step 9 integrated acceptance and outside-IDE build/run verification, then preserve the verified initial version.

**Actual prompt:**

```text
Proceed with Step 9 of PART1_PLAN.md. Follow AGENTS.md, run integrated acceptance checks, verify build/run outside IntelliJ, maintain the prompt log and relevant docs, and tag part1-initial once verification passes.
```

**Significant outcomes:** Verified a fresh local checkout with offline Maven clean/test (203 cases, no failures/errors/skips) and standalone GUI launches. Checked both characters, exact bonuses, native keyboard input, accessories/Undo, failed-load preservation, Kirby's full zero-resource recovery and real process-restart/load. Fixed a clipped replacement warning in commit 9e97477 and added regression assertions; repeated the clean build and inspected the fixed dialog. Reconciled affected pattern explanations and Activity/architecture diagrams. Preserved the verified initial application with `part1-initial`; no post-baseline refactoring or Step 10 work. Asset attribution details remain unconfirmed.

**Publication status:** Created the local annotated `part1-initial` tag at `05f3a10f53e4447f0f33b71559c343dd47e3ddc3`. Automatic approval review rejected publication to `https://github.com/Umar-Azizadah/BytePets`, requiring explicit approval for this exact repository transfer even after a read-only ownership check. No tag or branch was pushed; tag publication remains pending user approval. The subsequent documentation-only commit records this status without moving the baseline tag.

## P-014 — Implement the approved refactoring

**Purpose:** Complete Step 10's controller extraction and typed activity selection while preserving the initial baseline and observable behavior.

**Actual prompt:**

```text
Proceed with Step 10 of PART1_PLAN.md.

I have created a refactoring plan in docs/refactoring.md.

Implement the approved refactoring changes. Preserve existing functionality, gameplay rules, architecture, and all seven design patterns.

Ensure the initial working version is preserved before modifying application code. Rerun affected tests and update relevant UML diagrams and architecture documentation where necessary.

Update refactoring.md with the actual before-and-after implementation details, affected classes, maintainability benefits, and verified test results.

Maintain the prompt log. Do not introduce unrelated changes or expand the project scope.

Stop after completing Step 10.
```

**Significant outcomes:** Confirmed the unchanged local `part1-initial` tag at 05f3a10 preserves the pre-refactoring application. Extracted showPetView/bindPetActions/confirmReplacement in commit 4aae9c7; added package-private PlayActivity and typed/label-rendered selection in ed50a13. Strengthened the existing UI scenarios for exact activity effects/clips/defaults and one action/event after Back. The first clean attempt stopped on read-only objects in the generated Step 9 checkout; after removing that disposable checkout, clean/test passed all 203 cases with no failures/errors/skips. Focused Maven launch confirmed the dropdown labels/default/selection and normal shutdown. Updated actual before/after evidence, architecture prose and only Class UML/source preview. Gameplay/backend, seven patterns, dependencies and initial tag are preserved. No push, final tag or Step 11 work; initial-tag publication remains pending the earlier approval.

## P-015 — Final verification and tag

**Purpose:** Complete Step 11 using terminal checks only, then preserve the verified final version.

**Actual prompts:**

```text
Proceed with Step 11 of PART1_PLAN.md. Simply and quickly verify, no need for using Computer Use feature 
Stop after completing Step 10.
```

After clarification that this means completing Step 11 and stopping there, using terminal checks only:

```text
Yes
```

**Significant outcomes:** Fresh local checkout of b336fee passed offline Maven clean/test: 203 cases, no failures/errors/skips. Maven javafx:run exposed the identified checkout JVM's BytePets window and ended with BUILD SUCCESS/exit 0 after terminal-requested graceful closure. No Computer Use or new manual GUI inspection. Reviewed the five UML views and pattern/architecture mappings, checked SVG/link validity, and corrected stale documentation status/storage prose without application or diagram changes. Created local part1-final with the verified build inputs and final evidence; preserved part1-initial. No push or Step 12 work. The developer's untracked docs/video-guide.md remains untouched and outside the tag; publication and asset attribution are still pending.
