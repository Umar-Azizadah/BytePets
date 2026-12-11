# Context and requirements baseline

BytePets is a local, single-player virtual pet simulator for CS3560 Part 1. The player adopts Oshawott or Kirby, chooses a nickname, manages stats through actions and customizes appearance. The application runs as one desktop process with local persistence.

The [approved plan](PART1_PLAN.md#1-assignment-requirements-and-their-evidence) is the authoritative requirement-to-evidence mapping. Its Section 3 defines FR-01–FR-09; Section 2 defines numeric rules, character bonuses and the guaranteed recovery path. Link to these rules rather than maintaining competing copies.

Professor requirements: one monolithic application, at least seven justified patterns, context/requirements/use cases/architecture/UML, actual AI instructions, unit and acceptance tests, post-generation refactoring evidence, GitHub/setup and the specified video explanation. Tool choices and game rules come from the user-approved design, not the professor.

Quality goals: understandable Java, predictable action-driven behavior, no gameplay lockouts, domain independent of JavaFX/file I/O, clear feedback, reproducible build and concise docs. No services, database, real-time decay or extra packaging.

Step 4 implementation status:

| Requirement | Implemented and unit-tested | Remaining work |
| --- | --- | --- |
| FR-01 adoption | Factory Method creators supply the approved character defaults; nickname is trimmed and validated | Selection/nickname UI and session integration |
| FR-02 feedback | Character-specific welcome/feed/sleep messages; last successful message retained on failure | Stats display, moods and automatic UI updates |
| FR-03 actions | Feed cost/effects, Kirby's feeding bonus, free sleep and stat clamping | State/Strategy play and Oshawott's Training bonus in Step 5; UI wiring later |
| FR-08 invalid operations | Invalid construction is rejected; insufficient coins and full-energy sleep change nothing | Invalid save handling and application-level acceptance coverage |

Stat meters stay within 0–100 and coins are nonnegative. Valid initial data is required; action effects clamp at meter bounds. Nickname length counts Unicode code points after trimming (1–20), so an emoji counts as one character. Identity is immutable, with no public stat setters.

Free rest works at maximum hunger and zero coins, covering the first part of the recovery path. The complete earn/feed recovery scenario depends on Step 5. FR-04–FR-07 and FR-09 remain pending. The JavaFX window is still the setup screen; domain completion does not imply end-to-end feature acceptance.
