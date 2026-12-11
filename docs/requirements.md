# Context and requirements baseline

BytePets is a local, single-player virtual pet simulator for CS3560 Part 1. The player adopts Oshawott or Kirby, chooses a nickname, manages stats through actions and customizes appearance. The application runs as one desktop process with local persistence.

The [approved plan](PART1_PLAN.md#1-assignment-requirements-and-their-evidence) is the authoritative requirement-to-evidence mapping. Its Section 3 defines FR-01–FR-09; Section 2 defines numeric rules, character bonuses and the guaranteed recovery path. Link to these rules rather than maintaining competing copies.

Professor requirements: one monolithic application, at least seven justified patterns, context/requirements/use cases/architecture/UML, actual AI instructions, unit and acceptance tests, post-generation refactoring evidence, GitHub/setup and the specified video explanation. Tool choices and game rules come from the user-approved design, not the professor.

Quality goals: understandable Java, predictable action-driven behavior, no gameplay lockouts, domain independent of JavaFX/file I/O, clear feedback, reproducible build and concise docs. No services, database, real-time decay or extra packaging.

Current implementation supports only the setup window. FR-01–FR-09, character bonuses, recovery behavior and seven pattern implementations are planned, not complete.
