# BytePets use cases

Actor: local player. [Project design specifications](architecture.md#project-design-specifications); [Use Case UML](uml/use-case.puml); exact rules in [plan Section 2](PART1_PLAN.md#2-product-scope-and-proposed-behavior).

Shared contract: successful domain mutation captures a prior snapshot, commits effects, derives mood/appearance and publishes once. Failure/no-op preserves model/history and returns feedback separately from the stored successful message. See [action/history contract](architecture.md#action-and-history-contract).

PetSession implements this contract for feed/play/rest/accessory changes, with one-level undo and read-only notifications. It creates commands internally so callers need no mutable Pet access. Save/Load are session operations outside command history. The gameplay UI remains Step 8.

## UC-01 Adopt or replace

- **Goal/trigger:** start without a pet or choose New Pet, then submit type/nickname.
- **Preconditions:** application open; no active pet required.
- **Main:** show defaults/bonus; select character/name; validate; confirm if replacing; selected PetCreator adopts; install pet, clear undo, publish once and show pet screen.
- **Alternatives:** invalid name keeps adoption open with validation; cancel replacement returns to unchanged pet. Validate/construct candidate before replacing current model.
- **Postconditions:** specified defaults/welcome; disk save unchanged. Cancel/invalid input preserves pet/undo.
- **Trace/status:** FR-01/09; AC-01/09. Domain/session/replacement behavior and unchanged-save checks implemented/tested. Selection/confirmation UI remains planned.

## UC-02 Feed

- **Goal/trigger:** press Feed to reduce hunger.
- **Preconditions:** active pet.
- **Main:** validate at least 5 coins; FeedCommand follows shared contract; Pet applies character effect/clamping; display result.
- **Alternatives:** insufficient coins reports reason unchanged; hunger 0 still permits feeding at full cost.
- **Postconditions:** specified effects, Kirby bonus once, undo available; rejection preserves prior state/history.
- **Trace/status:** FR-02/03/08; AC-03/07. Domain/command/session/undo/notification path implemented and tested; UI planned.

## UC-03 Play

- **Goal/trigger:** select Training or Gentle Play and press Play.
- **Preconditions:** active pet; supported activity selected.
- **Main:** PlayCommand receives selected Strategy; current State checks permission, then energy cost is checked; shared contract applies effects and Oshawott Training bonus once; display result.
- **Alternatives:** Tired blocks both; Hungry blocks Training only; insufficient energy rejects unchanged. Hunger/happiness 100 alone never blocks Gentle Play.
- **Postconditions:** specified effects, mood/feedback and undo updated, or unchanged model/history on rejection.
- **Trace/status:** FR-02–04/08; AC-03–05/07. Domain play and command/session/undo/notification path implemented. Application acceptance covers recovery for both characters and representative boundary fixtures. UI remains planned.

## UC-04 Rest

- **Goal/trigger:** press Sleep to restore energy immediately.
- **Preconditions:** active pet.
- **Main:** validate energy below 100; SleepCommand follows shared contract; free at any hunger/coins; display result.
- **Alternatives:** full energy reports no change and retains undo; no timed sleeping state.
- **Postconditions:** specified effects and undo available, or unchanged model/history.
- **Trace/status:** FR-02/03/08; AC-03/05/07. Domain/command/session/undo/notification path implemented and tested; full-energy no-op preserves history. UI planned.

## UC-05 Customize

- **Goal/trigger:** toggle Hat or Bow.
- **Preconditions:** active pet.
- **Main:** validate selection changes; EquipAccessoryCommand snapshots and updates IDs; rebuild selected Base → Hat → Bow wrappers; notify/display description and layers.
- **Alternatives:** unchanged selection is a no-op; no event/history replacement.
- **Postconditions:** selected appearance, stats/coins unchanged; actual change undoable.
- **Trace/status:** FR-02/05/08; AC-06/07. Domain/command/Decorator/view/undo/notification path implemented and tested; rendering controls remain planned.

## UC-06 Undo

- **Goal/trigger:** press Undo to restore latest successful domain mutation.
- **Preconditions:** active pet and saved prior snapshot.
- **Main:** manager asks Pet to restore memento including previous message/accessories; derive mood/appearance; consume history; publish once/redraw.
- **Alternatives:** empty history reports unavailable unchanged; no redo or undo of adoption/load/save.
- **Postconditions:** exact prior model view; Undo unavailable.
- **Trace/status:** FR-02/06/08; AC-07. Core/accessory history, copied snapshots, prior-message restoration, derived mood/appearance and notification implemented/tested. UI planned.

## UC-07 Save

- **Goal/trigger:** press Save to persist current pet.
- **Preconditions:** active pet.
- **Main:** repository maps valid values to version-1 Properties; write/close sibling temporary file; replace slot; show success.
- **Alternatives:** write/replacement failure reports error, preserves current pet/undo and old usable save; no pet reports unavailable.
- **Postconditions:** current model saved; no model mutation, history entry or change event.
- **Trace/status:** FR-07/08; AC-08. Repository/session Save and prior-save preservation on write failure implemented/tested. UI and final outside-IDE restart check planned.

## UC-08 Load

- **Goal/trigger:** press Load, including from adoption screen.
- **Preconditions:** application open; no active pet required.
- **Main:** read complete Properties; validate version/required fields/enums/bounds; construct candidate; replace model only after validation; derive mood/appearance; clear undo; publish once and show pet screen.
- **Alternatives:** missing/corrupt/unsupported/invalid save reports reason; current pet/undo unchanged, or adoption screen remains if no pet.
- **Postconditions:** saved fields restored; no serialized mood/decorators/history.
- **Trace/status:** FR-02/07/08; AC-08. Validated repository/session Load, history reset, rebuilt appearance and failed-load preservation implemented/tested. UI and final restart check planned.
