# Use-case baseline

Actor: local player. The [approved plan, Section 3](PART1_PLAN.md#3-requirements-and-use-cases) contains the concise UC-01–UC-08 main/alternative flows and links them to the feature requirements. Maintain that table as the baseline; expand only where real implementation decisions require clarification.

For remaining implementation, the developer will provide and approve the use-case specifications and acceptance criteria. Before coding a feature, Codex must read its approved main/alternative flows and related UML, requirements and architecture, then derive relevant tests from the expected outcomes. Record links to the supplied artifacts and their approved revisions here when available; do not duplicate their full content. Missing or conflicting behavior must be resolved before dependent coding. See the [design checkpoint](PART1_PLAN.md#10-development-roadmap-and-approval-gates).

This workflow starts after Step 4. The table below records already implemented domain behavior; it does not imply those earlier operations were implemented from UML supplied in advance.

Step 4 provides these domain operations; the UI and application/session flows are still pending:

| Use case | Actual domain behavior |
| --- | --- |
| UC-01 Adopt | Call a concrete creator through `PetCreator.adopt(nickname)`; create a fresh pet with character defaults and a welcome message. Null, blank or overlong nicknames throw `IllegalArgumentException`; valid names are trimmed |
| UC-02 Feed | `Pet.feed()` checks the cost, applies the approved character effect and clamping, records the successful message and returns `ActionResult(true, message)`. Insufficient coins return a failure result without changing the pet |
| UC-04 Rest | `Pet.sleep()` is free regardless of hunger/coins, restores energy and raises hunger with clamping. At full energy it returns a failure result without changing the pet |

Undo snapshots and notifications will wrap these operations in Step 6. Replacement/cancellation, display and the remaining use cases are not implemented yet. Full action values and alternatives stay in the plan instead of being duplicated here.

Design UML: the developer supplies and approves the relevant Use Case, Class, Activity and Sequence diagrams, plus the monolithic architecture view, before remaining features are implemented. Keep those diagrams synchronized as implementation evolves and after refactoring. Substantive changes to flows or acceptance criteria require developer approval before dependent implementation; keep actual implementation and test results distinct from the specification.
