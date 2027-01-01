# Nocturne | Category 3 · Event Mini Game

## The booth problem

A visitor has one minute and a stranger is waiting behind them. The player needs a goal they can see immediately. The spectator needs a reason to stay. Nocturne gives the player three gold targets and shows the crowd whether the hunters can predict the next move.

## Try it

Extract the Windows x64 archive and open Nocturne.exe. Click Play booth or press B on the welcome screen. No name, login, installation or network connection is required. Click a gold prism to take a route, click another node to change it and click Echo to distract a pursuer. Collect three prisms, click the gate at twelve o’clock and race the next vault on the same clock. The keys 1–4 activate unlocked powers. The arrow keys also steer. The large dial shows remaining real seconds.

Press V in the booth to open the live top five. Drag that window to the second display. Leave the main window focused for keyboard controls. Esc ends a run. At the results or idle screen Esc returns to setup. Press Enter for the next guest or allow the results screen to reset automatically.

## What makes the decisions interesting

The ring network has 96 junctions. A seeded generator places bridges between closed loops. Breadth-first distances drive point-and-click routing and pursuit. After a bridge shift the engine rebuilds the graph and recalculates routes. Players can exploit the hunters’ expectations by changing direction or deploying a false signal. An intercepted decoy stuns a hunter and earns 150 points.

The Oracle weights available moves using observed direction counts and a preference for continuing straight. The panel reports the strongest relative weight at the first fork in a short forecast. It is a heuristic, not a calibrated probability or a measurement of reaction time. Scan draws projected routes that can become stale when a hunter changes targets.

## Fair play and turnover

Every visitor on a given local date starts with the same sequence of vaults. A prism earns 500 points, a green spark 20 and each escape 1,000. Energy and shields refresh on each escape. Echo is available immediately. Veil, Scan and Shift unlock after one, two and three total prisms respectively. The clock runs for up to 60 seconds while the simulation runs at 70% pace. A run also ends after the last shield or 20 seconds without an action. Results stay for nine seconds. No-input runs do not rank.

The local top five uses points and then shorter elapsed time. The scoreboard is per computer and date. Guest IDs are sequential. The game stores the date, guest counter and top five locally. The next guest gets a clean simulation. The results report records first input, hits, prisms, escapes, successful power activations and decoy interceptions. No external analytics are used.

## Validation and limits

Run the verification command in README.md. Checks include 100 simulated booth sessions, rollover, idle handling, score serialization, bridge reversal, all 30 campaign vaults and two-player controls. These are automated checks. They do not establish usability with real visitors, endurance on venue hardware, or compatibility with every monitor and graphics driver. Before an event, run the ten-person playtest described in PLAYTEST.md.

## Development

The Windows game uses Kotlin/JVM, LibGDX, LWJGL, Java2D, OpenGL and Gradle Kotlin DSL. IntelliJ IDEA tooling was used in the Kotlin development workflow. The route model, steering, abilities and rankings run locally. The optional campaign and multiplayer modes are separate from the short booth experience.

## How to read the booth report

The score for an escape competition is points. The separate five-axis profile is coaching feedback for one round. Each axis ranges from 0 to 100. A dash means no observation was available. The radar draws missing axes at the center, while the average excludes them. The advice targets the lowest rated axis.

* Reaction starts at 100 and subtracts 50 points per second of mean input delay after a nearby hunter warning. Responses are capped at two seconds. A resolved warning with no response is recorded as two seconds. The next action may be a movement or an ability attempt.
* Tactics is the percentage of warning episodes that end without a shield hit. A warning begins when an unstunned hunter comes within two graph steps.
* Navigation is the percentage of travel steps that reduce the shortest graph distance to a remaining prism or the unlocked exit. A useful detour can still lower this score.
* Deception is the percentage of Echo casts intercepted by a hunter.
* Resources is the percentage of unlocked ability attempts that successfully cast, reflecting cooldown and energy timing.

The second window displays the game during play. Gold dashes indicate a short route toward the predicted destination, red dashes are hunter plans, and mint shows the chosen path. Between attempts it switches to the full daily table.
