import java.awt.*
import kotlin.math.*

fun Dial.guide(page: Int, ring: Boolean) {
    val panel = Color(17, 32, 52)
    fun box(x: Int, y: Int, w: Int, h: Int, active: Boolean = false) {
        g.color = if (active) Color(16, 51, 59) else panel
        g.fillRoundRect(x, y, w, h, 22, 22)
        g.stroke = BasicStroke(2f); g.color = if (active) mint else Color(45, 65, 87)
        g.drawRoundRect(x, y, w, h, 22, 22)
    }

    fun cap(t: String, x: Int, y: Int, w: Int = 52) {
        g.color = Color(78, 97, 117); g.fillRoundRect(x, y + 5, w, 43, 12, 12)
        g.color = pale; g.fillRoundRect(x, y, w, 43, 12, 12)
        if (t in listOf("Left", "Right", "Up", "Down")) {
            val tx = g.transform; g.translate(x + w / 2, y + 21); g.rotate(
                listOf(
                    "Right",
                    "Down",
                    "Left",
                    "Up"
                ).indexOf(t) * PI / 2
            )
            g.color = ink; g.stroke = BasicStroke(3f); g.drawLine(-12, 0, 12, 0); g.drawLine(12, 0, 3, -9); g.drawLine(
                12,
                0,
                3,
                9
            ); g.transform = tx
        } else text(t, x + w / 2, y + 29, 21, ink, true)
    }

    fun lines(x: Int, y: Int, vararg body: String) {
        body.forEachIndexed { i, line -> text(line, x, y + 34 * i, 22, pale) }
    }
    g.color = ink; g.fillRect(0, 0, 1440, 910)
    text("N O C T U R N E    /    FIELD GUIDE", 44, 40, 16, gold)
    text("How to play", 40, 100, 48, pale, false, true)
    text("TIME PAUSED     /     0${page + 1}   OF   04", 1385 - 235, 79, 17, muted)
    listOf("01    Controls", "02    The heist", "03    Abilities", "04    Shortcuts").forEachIndexed { i, name ->
        box(40 + 340 * i, 132, 326, 62, i == page); text(
        name,
        203 + 340 * i,
        172,
        24,
        if (i == page) mint else muted,
        true
    )
    }
    when (page) {
        0 -> {
            for (i in 0..1) {
                val x = 40 + i * 690
                val active = ring == (i == 0)
                box(x, 226, 667, 508, active)
                text(if (i == 0) "Ring controls" else "Screen controls", x + 30, 280, 32, pale, false, true)
                text(if (active) "SELECTED" else "CLICK TO USE", x + 542, 276, 17, if (active) mint else muted, true)
                val cx = x + 333
                for (r in listOf(66, 101)) {
                    g.color = gold; g.stroke = BasicStroke(3f); g.drawOval(cx - r, 409 - r, r * 2, r * 2)
                }
                g.drawLine(cx, 308, cx, 343); dot(cx, 308, 8, mint); dot(cx, 343, 6, gold)
                if (i == 0) {
                    cap("Left", x + 60, 359); cap("Right", x + 555, 359)
                    text("Counterclockwise", x + 114, 447, 19, mint, true); text(
                        "Clockwise",
                        x + 554,
                        447,
                        19,
                        mint,
                        true
                    )
                    for (sign in listOf(-1, 1)) {
                        val a = cx + sign * 101; g.color = mint; g.fillPolygon(
                            intArrayOf(a - 10, a + 10, a),
                            intArrayOf(401, 401, 420),
                            3
                        )
                    }
                    cap("Z", x + 34, 539); text("Next bridge in", x + 103, 569, 21)
                    cap("X", x + 347, 539); text("Next bridge out", x + 416, 569, 21)
                    lines(
                        x + 34,
                        611,
                        "Left circles counterclockwise. Right is clockwise.",
                        "Z or Up goes in. X or Down goes out one ring.",
                        "On a bridge, Left or Right sets your exit direction.",
                        "Otherwise you resume your previous orbit."
                    )
                } else {
                    cap("Up", cx - 26, 353); cap("Left", cx - 84, 407); cap("Down", cx - 26, 407); cap(
                        "Right",
                        cx + 32,
                        407
                    )
                    cap("Z / X", x + 34, 539,78); text("In / out", x + 127, 569, 21)
                    cap("S", x + 347, 539); text("Stop at a node", x + 416, 569, 21)
                    lines(
                        x + 34,
                        611,
                        "Match the mint arrows on nearby paths. The ship",
                        "follows the curve. At the bottom, Right moves",
                        "counterclockwise. At the top it moves clockwise.",
                        "Tap back along your path to reverse."
                    )
                }
            }
            text(
                "C   Switch mode     /     Space   Reverse now     /     S   Stop at next node     /     Click a node   Auto-route",
                720,
                782,
                21,
                gold,
                true
            )
        }

        1 -> {
            box(40, 226, 650, 550); box(715, 226, 642, 550)
            val cx = 365;
            val cy = 502
            for (r in listOf(70, 131, 192)) {
                g.color = Color(166, 139, 91); g.stroke = BasicStroke(5f); g.drawOval(cx - r, cy - r, r * 2, r * 2)
            }
            g.drawLine(cx, 310, cx, 371); g.drawLine(cx, 572, cx, 633); g.drawLine(cx + 131, cy, cx + 192, cy)
            jewel(cx, 310, mint); text("EXIT   /   12 O’CLOCK", cx, 268, 18, mint, true)
            jewel(cx - 131, cy, gold); jewel(cx, 432, gold); jewel(cx + 192, cy, gold)
            dot(cx, 694, 18, mint); text("YOU", cx, 749, 19, mint, true)
            dot(cx + 131, cy, 16, red); dot(cx + 131, cy, 7, ink); dot(cx, 633, 7, mint)
            text("90", cx, 517, 37, gold, true)
            listOf(
                "01   Gather three prisms",
                "02   Find a bridge",
                "03   Evade red hunters",
                "04   Escape at the top"
            ).forEachIndexed { i, t ->
                val y = 279 + i * 132; text(t, 751, y, 26, gold)
                val body = listOf(
                    listOf(
                        "Each gold diamond gives 500 points and 20 energy.",
                        "Green sparks give 20 points and 14 energy."
                    ),
                    listOf(
                        "Short links join rings. Gold links shift every seven",
                        "seconds. Watch the countdown before crossing."
                    ),
                    listOf(
                        "You have three shields. A hit sends you back to",
                        "the start with three seconds of protection."
                    ),
                    listOf(
                        "Reach the outer gate with all three prisms before",
                        "90 seconds expire. Spare time earns bonus points."
                    )
                )[i]
                lines(751, y + 38, *body.toTypedArray())
            }
        }

        2 -> {
            val names = listOf("Echo", "Veil", "Scan", "Shift")
            val body = listOf(
                listOf(
                    "Send a decoy along your heading for five seconds.",
                    "A hunter that catches it freezes for two seconds.",
                    "Earn 150 points. Repeated tricks fool fewer hunters."
                ),
                listOf(
                    "Hide your signal for three seconds. Hunters chase",
                    "your last known position. Turn after activating it.",
                    "You can still be hit if you cross a hunter’s path."
                ),
                listOf(
                    "See predicted hunter routes in red for four seconds.",
                    "Oracle can change its target during a scan.",
                    "Use the signal log to see if it switched."
                ),
                listOf(
                    "Move the highlighted bridges back two slots.",
                    "The seven-second countdown restarts. Check where",
                    "the new link lands before committing to a turn."
                )
            )
            for (i in 0..3) {
                val x = 40 + (i % 2) * 690;
                val y = 226 + i / 2 * 275
                box(x, y, 665, 253); cap((i + 1).toString(), x + 30, y + 29); text(
                    names[i],
                    x + 103,
                    y + 63,
                    32,
                    gold,
                    false,
                    true
                )
                text(
                    "${listOf(20, 30, 15, 20)[i]} energy    /    ${listOf(5, 8, 6, 4)[i]}s cooldown",
                    x + 403,
                    y + 59,
                    19,
                    mint
                )
                lines(x + 30, y + 120, *body[i].toTypedArray())
            }
            text(
                "Start with 80 energy. Collect sparks to refill up to 100. A timer on a power means it is cooling down.",
                720,
                794,
                20,
                muted,
                true
            )
        }

        3 -> {
            val keys = listOf("Enter", "N", "P", "D", "R", "L", "H", "C", "V", "F11", "M", "S")
            val actions = listOf(
                "Start, pause or resume",
                "Roll a new board",
                "Practise this seed without ranking",
                "Watch the AI play a fixed board",
                "Replay your last manual inputs",
                "Show local top five wins",
                "Open or close this guide",
                "Change control mode",
                "Open a spectator window",
                "Toggle fullscreen",
                "Toggle sound effects",
                "Stop at the next node"
            )
            for (i in keys.indices) {
                val x = 40 + i / 6 * 690;
                val y = 227 + i % 6 * 79
                box(x, y, 665, 68); cap(keys[i], x + 15, y + 10, 93); text(actions[i], x + 136, y + 43, 22)
            }
            text(
                "GAMEPAD    /    D-pad moves     ·     X reverses     ·     A, B, Y, LB use powers     ·     RB opens help     ·     Start pauses",
                720,
                754,
                20,
                mint,
                true
            )
            text(
                "N opens level selection. F1 Easy 55%   /   F2 Normal 75%   /   F3 Expert 100%. Win and press Enter to advance.",
                720,
                794,
                19,
                muted,
                true
            )
        }
    }
    cap("Left", 40, 826); text("Previous", 111, 856, 21)
    cap("Right", 321, 826); text("Next page", 391, 856, 21)
    text("Select a tab or press 1–4", 795, 856, 20, muted, true)
    cap("H", 1142, 826); text("Close guide", 1212, 856, 21, gold)
}
