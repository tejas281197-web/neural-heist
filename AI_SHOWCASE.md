# When the ship took the wrong bridge

The most useful playtest report was simple. Left and Right felt predictable until the player entered a bridge. The original implementation treated motion along a ring and motion between rings as changes to a single direction. A repeated bridge input could schedule another crossing. Starting on a bridge could leave no angular heading to resume.

## How we investigated

The developer supplied playtest observations and chose the intended movement rules. Codex helped inspect state transitions, implement Kotlin changes and generate regression checks. JetBrains IntelliJ IDEA Community’s bundled Kotlin compiler supported the initial JVM port. Its command-line formatter was applied to the simulation, desktop entry point, renderer and illustrated guide. Gradle Kotlin DSL builds the game and the Windows runtime is packaged with jpackage.

The solution separates the orbit heading from the next bridge request. The same vertical input during a crossing is ignored. A horizontal input changes the exit heading. An opposite bridge input reverses along the current segment by swapping endpoints and mirroring elapsed travel time. This keeps the rendered position continuous.

## Evidence that can be reproduced

Open Engine.kt and BridgeChecks.kt under src/main/kotlin. Run the verification entry point in README.md. It exercises 800 crossing cases across both directions, alternate key mappings, repeated input, heading changes, solo and split screen. A separate regression covers starting on a bridge and reversing partway across.

The next problem was different. A correctly drawn button could still select the wrong option because Java2D measured from the top of the window and the OpenGL viewport measured from the bottom. The packaged smoke test now feeds clicks through the viewport and checks the resulting selections.

For the booth edition we applied the same approach to reset behavior. Booth.kt runs 100 automated sessions and checks fresh state, score ordering, ability gating, idle handling and local date rollover. Automated tests catch regressions. Whether a new player understands the first move without coaching still requires a real playtest.

This account covers the tools actually used. The in-game hunter is a deterministic prediction heuristic. No cloud AI service, JetBrains AI agent or external esports dataset is needed to run it.
