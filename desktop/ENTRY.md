# Nocturne

## One-line pitch

Make a hunter chase the wrong signal, steal three prisms and beat the next fan to the top of a live, offline leaderboard.

## Category 3 · Event Mini Game

At a busy booth, a visitor should be able to join without an account, and the person behind them should have something to watch. Nocturne opens its booth challenge in one click. Each guest gets a minute to outwit three AI hunters on a vault of rotating rings. Click a gold prism to move, launch a decoy to split pursuit, then escape through the top gate. Every escape starts a new vault on the same clock.

The hunters use movement history to anticipate turns. Their prediction is visible on the player screen, and the second window shows the current challenger and the daily top five. The same daily vault sequence makes the scores comparable. Results show what happened, including how many decoys actually caught a hunter. After nine seconds the game resets for the next guest.

The Windows build uses Kotlin/JVM, LibGDX and OpenGL. We used IntelliJ IDEA tooling to develop the Kotlin implementation, and Codex to assist with iteration, tests and documentation. The booth requires no network. The desktop edition also includes a separate 30-vault campaign and local two-player modes.

## Reproduce the demo

Open Nocturne.exe, press B from setup and click a gold prism. Press V to open standings. The local video uses automated inputs to demonstrate the same gameplay loop. See METHODOLOGY.md for scoring and limitations, AI_SHOWCASE.md for development evidence and PLAYTEST.md for a proposed in-person trial.
