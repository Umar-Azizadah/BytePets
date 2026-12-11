# Monolithic architecture baseline

One non-modular Maven project launches one JavaFX application in one JVM. No network services or separate application components are deployed.

Implemented now: `BytePetsApp` creates a Stage and Scene, loads local CSS and wires a button event handler. No gameplay model or persistence exists yet.

Planned dependency direction: UI → application → domain; the application layer also calls local persistence. Domain code must not import JavaFX or perform file I/O. The proposed package/class outline and seven pattern participants are in [plan Sections 4–5](PART1_PLAN.md#4-monolithic-architecture-and-class-outline). The architecture diagram will show these packages inside a single process and the save file outside it.

Current request flow: Check setup button → JavaFX event handler → status Label text update. The final command/domain/memento/observer request flow will replace this temporary interaction during gameplay development.
