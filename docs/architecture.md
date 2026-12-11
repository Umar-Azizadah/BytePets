# Monolithic architecture baseline

One non-modular Maven project launches one JavaFX application in one JVM. No network services or separate application components are deployed.

For the remaining implementation, architecture and UML are developer-supplied, developer-approved design specifications. Codex must reference the relevant approved architecture, Class/Activity/Sequence diagrams, requirements, use cases and acceptance criteria before adding components or behavior. The package outline in the plan remains the current baseline; specific remaining designs must pass the [Section 10 checkpoint](PART1_PLAN.md#10-development-roadmap-and-approval-gates). Link the approved artifact paths/revisions here when supplied rather than treating this document only as a description generated from completed code.

Maintain the diagrams and architecture explanation during implementation and after refactoring. Resolve missing/conflicting specifications and obtain approval for substantive boundary, responsibility or interaction changes before implementing them. Routine updates to actual class names and relationships should keep the diagrams accurate without duplicating explanations across documents.

The implemented behavior below preserves the actual Steps 1–4 history; the new checkpoint applies prospectively and does not require repeating those steps.

Implemented now: `BytePetsApp` still displays the setup window. The independent `domain` package contains `Pet`, `PetType`, `ActionResult` and the Factory Method creators. There is no persistence or application/session layer yet.

Planned dependency direction: UI → application → domain; the application layer also calls local persistence. Domain code must not import JavaFX or perform file I/O. The proposed package/class outline and seven pattern participants are in [plan Sections 4–5](PART1_PLAN.md#4-monolithic-architecture-and-class-outline). The architecture diagram will show these packages inside a single process and the save file outside it.

Current request flow: Check setup button → JavaFX event handler → status Label text update. The final command/domain/memento/observer request flow will replace this temporary interaction during gameplay development.

Step 4 domain flow: caller → `PetCreator.adopt(name)` → overridden `createPet(name)` → validated `Pet` with character defaults → caller receives a fresh pet. Both creators produce the same Pet class; they vary its configuration rather than introduce behaviorless pet subclasses.

`Pet` owns private mutable stats and immutable type/nickname. Its constructor rejects invalid initial data. `feed()` and `sleep()` validate before mutation, clamp meter effects and return `ActionResult`; expected failures leave all data, including the previous successful message, intact. Kirby's feeding bonus is a focused type check inside the domain. No JavaFX, storage or additional dependencies are used by the domain. Oshawott's Training bonus and State/Strategy integration are next.
