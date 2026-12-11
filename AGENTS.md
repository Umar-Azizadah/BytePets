# BytePets guidance

- Follow `docs/PART1_PLAN.md` and the user's latest instructions. Keep work scoped to Part 1.
- Distinguish professor requirements from recommendations. Favor simple Java/Maven/JavaFX code the student can explain; guide JavaFX setup when reached.
- Preserve all seven patterns: Factory Method, State, Strategy, Observer, Decorator, Command and Memento. Use only Training and Gentle Play strategies.
- Keep domain rules independent of JavaFX and file I/O. Preserve the documented character bonuses and recovery path from zero energy/coins and maximum hunger.
- Maintain concise docs and Use Case, Class, Activity and Sequence UML plus one monolithic architecture diagram. Avoid duplicate explanations.
- Log actual AI prompts, their purpose and significant outcomes in `docs/ai/prompts.md` as work occurs.
- Include unit and acceptance tests; report only checks actually run. Use documented Maven commands once the build exists.
- Preserve the first complete working implementation as `part1-initial`; make justified refactoring commits afterward and document before/after benefits before `part1-final`.
- Keep the professor's original assignment document local and out of public Git history. Do not commit secrets, build output, IDE state or local saves.
- Avoid new dependencies, custom installers, distribution packaging and features without a concrete need in the approved scope.

## Design specifications

- The developer provides and approves requirements, use cases, architecture, UML and acceptance criteria for the remaining implementation. Read the relevant approved artifacts before implementing each feature; see the design checkpoint in plan Section 10.
- Record the approved artifact paths/revisions in the affected documentation. Implement and derive tests from those specifications; do not infer design approval from code generated afterward.
- If required specifications are missing, conflicting or unclear, resolve that with the developer before dependent implementation. Existing approvals persist; do not ask again for decisions already covered by the approved specifications.
- Maintain diagrams alongside implementation and after refactoring. Obtain approval for substantive design changes before implementing them; keep names and relationships synchronized with the code.
- Preserve the actual history: Steps 1–4 preceded this checkpoint. Do not repeat them or rewrite existing prompt entries to imply a different development sequence.

## Development Efficiency

- Do not revisit completed roadmap steps unless a blocking issue arises.
- Prefer terminal commands over graphical computer control.
- Do not perform redundant verification across multiple environments.
- Update only documentation affected by the current task.
- Keep implementation and verification proportional to the task.
- Follow the explicitly requested roadmap step.
- Avoid unnecessary exploration, tooling, and scope expansion.
