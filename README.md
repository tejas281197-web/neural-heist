# Neural Heist

[Play in your browser](https://tejas281197-web.github.io/neural-heist/) or download the repository, extract it and open index.html. No login, server, installation or network connection is needed for local play. Designed for a landscape booth screen. Use a current desktop browser.

## The challenge

Click a node to send the teal ship through three gold cores and escape through the top gate in 90 seconds. Up moves inward, down outward, right clockwise and left counterclockwise. WASD works too. Swipe or tap the direction controls on touch devices. Space pauses. Collect teal squares for energy. Q launches a decoy, E conceals your movements and R exposes planned hunter routes. Contact still costs a shield during blackout.

## For judges

Choose AI demo to watch a deterministic computer player complete the route. After extraction choose Mind replay and scrub the timeline. Around 3 seconds a decoy distracts a hunter. Compare the predicted junction choices before and after Blackout. Play again to try a different strategy. Only the personal best is persisted locally.

## How NEXUS works

Three hunters pursue the latest observed position, anticipate a four-step destination, or guard a remaining objective. The Oracle counts observed directions at junctions with a one-count prior and a forward bias. Its displayed percentage is a relative weight among available exits, not measured accuracy. After a successful lure, fewer hunters chase copies. Learning resets per run. The replay stores the actual simulation at ten snapshots per second.

## How it was built

The JetBrains Kotlin 2.3.21 JVM compiler compiled Routes.kt. This program generates the spiral coordinates and candidate links. Each new vault uses a random 32-bit seed. A seeded shuffle and randomized Kruskal algorithm connect every node. Additional links eliminate dead ends and introduce cycles. Breadth-first search computes shortest distances. Copy vault link to reproduce a board. The AI demo uses seed 1. JavaScript runs the decision model and fixed-step simulation. Canvas draws the artwork. Sound effects use Web Audio. Codex assisted with implementation, testing and documentation. No external game assets or paid APIs.

Run node test.cjs with Node 22. To regenerate routes with a standalone Kotlin compiler run kotlinc Routes.kt -include-runtime -d routes.jar then java -jar routes.jar in this folder. Alternatively build.ps1 uses the Kotlin compiler bundled in Gradle 9.6.1 on Windows. Run node pack.cjs to create a single HTML file one directory above the project.
