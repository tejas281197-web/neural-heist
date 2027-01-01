# Nocturne | Neural Heist

Extract the whole Windows archive and open Nocturne.exe. Keep app and runtime beside the launcher. Windows x64 with OpenGL is required. No browser, sign-in, network or separate Java installation is needed.

## Booth challenge

Click Play booth or press B on the welcome screen before editing a nickname. Click gold prisms to route the ship, click Echo to distract hunters and click EXIT when all three are collected. V opens the daily scoreboard in a second window. Esc ends the current attempt. Results reset in nine seconds. Press Enter to play again. The booth runs offline. Read METHODOLOGY.md for scoring, instructions and limits.

## Automated checks

With JDK 17 and Gradle 9.6.1 on PATH, run gradle installDist followed by java -cp "build/install/Nocturne/lib/*" DesktopKt --verify from this folder. Tests write sample screenshots under build. Only use the optional --smoke argument with a fresh empty output folder. The special output name capture.txt runs a frame export for demo production, writing numbered PNG files into that folder.

## First run

Press H to read the guide alongside the current board. D shows the AI solving a fixed challenge. Press N for a new random layout and Enter to start, or press P to practise the displayed seed. Enter pauses and resumes.

Collect the three amber diamonds before the 90-second clock runs down. Then go to the gate at the very top of the outer track. Each prism gives 500 points and restores 20 energy. Green sparks give 20 points and 14 energy. Three hits end a run. Escaping earns 20 points for each remaining second, rounded up after multiplication.

Press H for four illustrated pages. Click a tab, press 1 to 4 or use Left and Right to browse. Click a control card or press C to change the saved control scheme.

Ring is the default. Right travels clockwise and Left travels counterclockwise. At the bottom of the dial clockwise motion goes toward the left side of the screen. While gliding, Z or Up queues one inward crossing and X or Down queues one outward crossing. The ship resumes its orbit after crossing. During the crossing press Left or Right to choose your exit orbit. Repeating the same bridge command on the bridge is ignored. An opposite bridge command reverses the crossing. From rest directly on a bridge the default exit is clockwise unless you choose a direction. Press the opposite orbit direction to reverse immediately.

Screen mode uses the four arrow keys shown on nearby paths. Turn by matching a mint arrow at the next junction. Z and X turn inward and outward. Space reverses.

In either mode press Space for instant reversal or S to stop at the next node. Click a node to route there. A shifting bridge can change that route.

1. Echo costs 20. A decoy attracts hunters for five seconds. An interception stuns one and earns 150 points. Hunters become harder to fool.
2. Veil costs 30. Hunters use the last visible location for three seconds.
3. Scan costs 15. Reveal predicted paths for four seconds. Oracle can feint during a scan.
4. Shift costs 20. Move the highlighted bridges back two positions and reset the seven-second shift timer.

R replays recorded moves from the last manual run in this session. Starting another manual run replaces that recording. L shows the best five completed competitive scores stored on this PC. Practice, demo and replay scores are excluded. V opens a mirrored spectator window. Close it before exiting. F11 switches fullscreen. M toggles effects. With a standard GLFW gamepad, use the D-pad, Start, X to reverse, A/B/Y/left bumper for powers and right bumper for help.

## Building

Open this directory in IntelliJ IDEA using JDK 17 and Gradle 9.6.1. Run gradle run or use package.ps1 with Gradle and the JDK tools on PATH and a fresh build/release folder. The verification command runs 100 generated boards, checks the reference demo and tests opposite-arrow and X reversal. The executable accepts --smoke=C:\Temp\result.txt with an existing writable parent for a short automated graphics test.

Engine.kt handles seeded graphs, player motion, hunters and simulation at 40 ticks per second. Dial.kt uses Java2D for the instrument panel and playfield. Desktop.kt uses LibGDX and LWJGL for the window, input, audio and OpenGL shader presentation. The game is 2D. All runtime game code is Kotlin/JVM.

Uses Kotlin 2.3.21 and libGDX 1.13.1 (Apache 2.0), LWJGL 3 (BSD), and the packaged Eclipse Temurin runtime (see runtime/legal). This local test build is unsigned.


## Three levels

Choose a speed before playing by clicking a level or pressing F1 (Easy, 55%), F2 (Normal, 75%) or F3 (Expert, original speed). Press N to abandon a run and return to the selector. Easy is the launch default. The ship, hunters, bridge shifts and all timers share one game clock. The 90 game seconds last approximately 164, 120 or 90 real seconds respectively.

After winning a ranked heist, press Enter for a fresh board at the next level. Clearing Expert completes the sequence. Enter then begins again at Easy. A loss keeps the current difficulty. Each level has its own top five. Historical scores belong to Expert. Replay restores the recorded speed.

## Players and rankings

At launch read the mission briefing. Click Edit or press Tab and type a nickname. The first typed character replaces the existing name. Pick one of four emblems by clicking it or using Left and Right outside the text field. Outside the name field, M cycles modes, C toggles steering, Up and Down choose difficulty and Left and Right choose an emblem. Click a starting level or press F1, F2 or F3. Enter finishes typing. Press Enter again to continue. Play as Guest if you prefer. Only the latest profile is remembered for the next launch.

Click New player or press F4 to hand off the game. Escape cancels setup outside the name field. Confirming a new player replaces any current run and clears the session replay. Press L for local rankings, then use the tabs or Left and Right to compare levels. Scores are per completed heist, with faster game time breaking ties. Legacy means the score predates profiles. Nicknames and emblems are public to anyone using this local game. They are not authenticated accounts.

## Two players on one keyboard

Select a mode on the welcome screen with the mouse or M. Confirm each nickname and emblem in turn. Both pilots use the chosen difficulty. Press Enter on the controls screen to start together. Enter pauses, resumes or sets up a rematch. F4 returns to setup. F11 switches fullscreen.

| Action | Player 1 | Player 2 |
| --- | --- | --- |
| Orbit left or right | A / D | Left / Right |
| Inward or outward bridge | W / S | Up / Down |
| Reverse | Q | Slash |
| Stop | E | Period |
| Echo, Veil, Scan, Shift | 1 2 3 4 | 7 8 9 0 |

Use the number row. Each player has their own copy of the same starting maze and independent hunters. Shift changes only your bridges. The four powers cost 20, 30, 15 and 20 energy respectively.

- PvP Race awards the first escape or last surviving pilot a win. Simultaneous escapes, double elimination or a timeout draw.
- Co-op shares progress on the three marked prisms. Divide the targets and both reach the exit. A player who escapes waits for their partner. Losing either player ends the run.
- Sprint ends at 30 game seconds or when both pilots have finished. The highest score wins. Early escapes earn the regular time bonus. Eliminated players retain their score.

Player 2 can use Z and X for inward and outward crossings. Each player can select Ring or Screen controls in setup. F1 and F2 toggle the respective player during a match. Click a node or ability on either board to use it. In Screen mode WASD and the arrow keys follow the displayed directions. In Ring mode an inward or outward command from rest finds the nearest matching bridge. They are local only, with no online services. The solo leaderboard, replays, audio effects and progression are reserved for solo play. Only Player 1 is remembered on the next launch.



## First-time instructions

When you confirm a new nickname, a short guide appears before play. H opens the illustrated manual and H closes it again. Enter or Continue acknowledges the instructions. Escape returns to setup without acknowledging them. Each multiplayer nickname gets its own controls. The game remembers acknowledged nicknames locally, ignoring case. Players using the same nickname, including Guest, share that history. Use H from setup to revisit the full guide.

## Campaign | The thirty vaults

Click Campaign in setup and choose a speed. Easy, Normal and Expert adjust the clock independently of your campaign progress. Use the same nickname to resume on this PC. Guest players share the same progress. The map highlights the next unlocked vault. Click any unlocked tile and Start vault, or use arrows and Enter. You can replay cleared vaults. B returns to the map, R retries the current layout and N leaves the campaign for ordinary solo play. Esc from the map returns to the current board or setup.

Each chapter has six stages with fixed layouts for repeatable challenges. Brass Meridian introduces ring navigation. Glass Reef adds predictive pursuit. Ember Forge alternates sparse and dense bridge bands. Violet Circuit adds prism interception. Midnight Crown forces the player through two middle bridges. Hunters speed up and bridge shifts become more frequent. Each sixth vault adds a violet boss and two waves of three prisms. The second wave rotates every bridge band and refills energy. Finish both waves and escape within the same 90 game seconds.

Red X mines appear from vault 3. A mine costs 20 energy unless shielded. Vault 4 unlocks Pulse (5), which stuns hunters within four steps for 2.5 game seconds. Vault 10 unlocks Ward (6), which shields against collisions and mines for four game seconds. Both cost 25 energy and have separate 10-second cooldowns.

Progress saves on escape. The current position within an unfinished vault is not saved. Campaign is single-player and separate from solo leaderboards and manual replays.

## Campaign prism defenses

Open the map or enter a vault and press G for the defense guide. A gold number above a prism shows the power needed to collect it. Mint means the protection is down. A pair such as 3+5 needs both effects active together. The side panel tracks the selected or nearest guarded prism. Unmarked prisms are free to pick up.

1. Echo needs a live decoy on a different node when collecting the prism. An intercepted decoy no longer fools the twin sensor.
2. Veil must hide you from the camera at pickup.
3. Scan reveals the cipher for four game seconds.
4. Shift rotates the highlighted bridges. If triggered within four graph steps of a phase gate, it also aligns that gate for four seconds.
5. Pulse within four steps of a sentry to disable it for 2.5 seconds. It also stuns nearby hunters.
6. Ward protects against the laser grid for four seconds. The grace period after a hit does not count.

In vaults 1–4 one guarded prism teaches a single power. Vaults 5–12 spread different powers across multiple prisms. From vault 13 all three are guarded. From vault 15 some need two simultaneous effects. Vaults 24–30 require all six powers in three pairs. Boss waves change the combinations, reset ability cooldowns and restore energy. Energy regenerates at 5 per game second in Campaign. Regular solo and multiplayer rules are unchanged.


## Spectator and visitor feedback

During booth play press V for a live map with hunter paths, predictions and daily standings. The post-run chart gives five game-specific scores and a tip. See METHODOLOGY.md for the formulas and limitations. For a supervised trial with consenting visitors use F8 from setup. See PLAYTEST.md for local CSV collection. All other modes work without enabling feedback.
