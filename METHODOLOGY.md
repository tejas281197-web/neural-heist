# Neural Heist — Nocturne

Category 3 · Event Mini Game

## Pitch

Steal three prisms from a clockwork vault while hunters learn your moves. Scan their plans, watch for a bluff, and reverse the bridges to escape.

## Why a clockwork vault?

A visitor waiting in line can point to a destination and start playing. A spectator can follow the same three gold targets, watch a hunter take the bait and see the score on a separate monitor. Each round lasts up to 90 seconds. The result screen shows first-prism time, hits and successful distractions.

## Approach

The vault contains 96 positions on six rings. A seeded generator chooses four bridges between each pair of adjacent rings. Each ring forms a closed circuit, so rotating a bridge group preserves a route to every objective. The game recalculates shortest paths after each shift. A player can select a destination or steer with individual turns.

One hunter pursues the last signal, another estimates future movement from direction choices, and the third anticipates bridge changes and guards objectives. A scan reveals a prediction, but the Oracle can change targets after it detects observation. Review compares the violet forecast with red routes. The percentages describe relative direction weights, not measured prediction accuracy.

## Booth design

Booth mode starts with clean opponent memory. A new vault replaces the results after 15 seconds. A local top ten uses anonymous player numbers and rolls over at midnight. A second browser window can show scores without Wi-Fi. AI demonstrations and the separate Adaptive practice mode do not qualify. Adaptive practice retains direction preferences locally between games.

## Tools and development

I used IntelliJ IDEA Community 2025.2.6.6 through its command-line tools to format the Kotlin generator. I compiled that generator with the Kotlin JVM compiler bundled with the IDE and ran it with Java 17 to produce the vault links and bridge patterns used by the game. I compared the generated data with a second Kotlin build. The browser runs JavaScript, Canvas and Web Audio. Codex assisted with implementation, testing and documentation. No external telemetry or hosted inference is needed.

## How to judge

Start in Booth mode. Click the gold prisms, avoid red hunters and reach EXIT. Try Scan and Reverse. Finish a run to see the ranking, then wait for reset or choose New vault. Select Watch AI play for a reproducible example. Choose Review promptly after the demo and scrub through seconds 2–6 to inspect a feint. The local scoreboard opens from Top 10.

## Validation

Automated checks covered 1,000 layouts, 200 sequential fresh booth simulations, 50 additional runs, time expiry, learning isolation, ranking and daily rollover. A browser test verified a score reaching the spectator window and a fresh start after the reset countdown. These checks do not replace a full-day event rehearsal.
