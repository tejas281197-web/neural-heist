# Nocturne | Why the right arrow moved left

At the bottom of a clock face, clockwise motion goes left. That was the first thing a player noticed about the controls in Neural Heist. The original mapping made sense to the maze generator and felt wrong to the person steering.

## From feedback to a repeatable test

I used Codex to iterate on the controls and write regression tests. The first correction projected every available exit onto the requested screen direction. That fixed the direction but left the ship creeping one step at a time. Playtesting led to continuous travel at 175 milliseconds per segment. A second design change let the player reverse immediately by swapping the endpoints and mirroring the time already spent travelling. The ship stays at the same point on the arc when it turns back.

The tests in [test.cjs](test.cjs) now check the direction at all 96 positions, reverse on every edge of a sample vault at four fractions of a move, and check that the player can turn back again after a curve. That made small control changes easier to verify without manually replaying every junction.

## Where IntelliJ IDEA helped

The motion code depends on consistent ring links. I used IntelliJ IDEA Community 2025.2.6.6 through its command-line formatter on [Routes.kt](Routes.kt), then its bundled Kotlin JVM compiler 2.1.21 and Java 17 to regenerate [routes.js](routes.js). I compared the result with a separate Kotlin 2.3.21 build. Both produced the same output, so I could test movement changes against a stable track definition.

The full project inspection could not resolve the Java SDK. I relied on the successful compilation, file comparison and runtime tests for verification. Codex ran separately from IntelliJ. I did not use Junie or JetBrains Air.

## What carried over to the booth

The same testing approach caught another issue. Learning between rounds makes practice interesting but gives a new visitor someone else's opponent. Booth mode now resets those weights and keeps only anonymous local rankings. The test suite simulates 200 consecutive fresh starts, and a browser check verified that the second window received a score before the play station reset.
