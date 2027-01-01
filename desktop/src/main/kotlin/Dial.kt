import java.awt.*
import java.awt.image.BufferedImage
import kotlin.math.*

class Dial {
    val image = BufferedImage(1440, 910, BufferedImage.TYPE_INT_ARGB)
    val g = image.createGraphics().apply {
        setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
    }
    val gold = Color(255, 208, 121)
    val mint = Color(99, 255, 223)
    val red = Color(255, 91, 114)
    val pale = Color(239, 237, 224)
    val muted = Color(155, 177, 201)
    val ink = Color(7, 15, 29)
    fun text(
        t: String,
        x: Int,
        y: Int,
        size: Int = 19,
        c: Color = pale,
        center: Boolean = false,
        serif: Boolean = false
    ) {
        g.color = c; g.font = Font(if (serif) "Georgia" else "Segoe UI", if (size >= 23) 1 else 0, size)
        g.drawString(t, x - (if (center) g.fontMetrics.stringWidth(t) / 2 else 0), y)
    }

    fun dot(x: Int, y: Int, r: Int, c: Color) {
        g.color = c; g.fillOval(x - r, y - r, r * 2, r * 2)
    }

    fun glow(x: Int, y: Int, r: Int, c: Color) {
        g.paint = RadialGradientPaint(
            x.toFloat(),
            y.toFloat(),
            r.toFloat(),
            floatArrayOf(0f, 1f),
            arrayOf(Color(c.red, c.green, c.blue, 135), Color(c.red, c.green, c.blue, 0))
        )
        g.fillRect(x - r, y - r, r * 2, r * 2)
    }

    fun jewel(x: Int, y: Int, c: Color, r: Int = 14) {
        glow(x, y, r * 3, c); g.color = c; g.fillPolygon(
            intArrayOf(x - r, x, x + r, x),
            intArrayOf(y, y - r - 4, y, y + r + 4),
            4
        ); dot(x, y, 5, ink); dot(x, y, 2, pale)
    }

    fun draw(s: Vault, mode: String, ringMode: Boolean, scores: List<Int>, sound: Boolean,level:Level=Level.EASY,partial:Float=0f,player:Pilot=Pilot()) {
        val accent=if(s.stage>0)hues[chapter(s.stage)] else gold
        g.color = ink; g.fillRect(0, 0, 1440, 910)
        g.paint = RadialGradientPaint(
            958f,
            455f,
            535f,
            floatArrayOf(0f, .7f, 1f),
            arrayOf(Color(24, 48, 72), Color(12, 29, 49), ink)
        )
        g.fillRect(480, 0, 960, 910)
        g.translate(480, 0)
        for (i in 0..255) {
            val (x, y) = polar(421.0, i / 16.0)
            val (a, b) = polar(if (i % 16 == 0) 442.0 else if (i % 4 == 0) 431.0 else 425.0, i / 16.0)
            g.color = if (i % 16 == 0) gold else Color(101, 95, 81); g.drawLine(
                x.toInt(),
                y.toInt(),
                a.toInt(),
                b.toInt()
            )
        }
        for (i in 0..5) {
            val r = 105 + i * 58;
            val h = (r * .942).roundToInt()
            for ((w, c) in listOf(
                13f to ink,
                9f to if(s.stage>0)accent.darker() else Color(129, 109, 77),
                6f to Color(29, 40, 52),
                1f to Color(93, 88, 76)
            )) {
                g.stroke = BasicStroke(w); g.color = c; g.drawOval(480 - r, 455 - h, r * 2, h * 2)
            }
        }
        fun line(i: Int, j: Int, c: Color, w: Float) {
            val (x, y) = pos(i); val (a, b) = pos(j)
            g.stroke = BasicStroke(w); g.color = c; g.drawLine(x.toInt(), y.toInt(), a.toInt(), b.toInt())
        }
        s.bridges.forEachIndexed { r, row ->
            for (k in row) {
                val i = r * 16 + k; line(i, i + 16, ink, 13f); line(
                    i,
                    i + 16,
                    if (r == s.band) gold else muted,
                    7f
                ); line(i, i + 16, ink, 3f)
            }
        }
        if (s.link > s.t) s.forecast.forEach { it.toList().zipWithNext { a, b -> line(a, b, red, 3f) } }
        s.goal?.let { path(s, s.p.x, it).toList().zipWithNext { a, b -> line(a, b, mint, 2f) } }
        for (i in 0..95) {
            val (a, b) = pos(i);
            val x = a.roundToInt();
            val y = b.roundToInt()
            dot(x, y, 7, ink); dot(x, y, if (i in s.dots) 5 else 3, if (i in s.dots) mint else gold)
            if (i in s.cores) jewel(x, y, gold)
            if(i in s.mines){
                dot(x,y,12,ink);g.stroke=BasicStroke(3f);g.color=red
                g.drawLine(x-6,y-6,x+6,y+6);g.drawLine(x-6,y+6,x+6,y-6)
            }
        }
        text(if (s.cores.isEmpty()) "EXIT" else "LOCKED", 480, 52, 17, if (s.cores.isEmpty()) mint else muted, true)
        jewel(480, 83, if (s.cores.isEmpty()) mint else muted, 10); dot(480, 455, 90, ink)
        text(if(boss(s.stage))"PHASE "+s.phase else "T I M E", 480, 418, 15, accent, true)
        text("%02d".format(ceil(90 - s.t).toInt().coerceAtLeast(0)), 480, 477, 58, pale, true, true)
        text("${3 - s.cores.size} / 3", 480, 511, 21, mint, true)
        fun unit(a: UnitState, c: Color, enemy: Boolean) {
            val f = ((s.t + partial - a.at) / a.period).coerceIn(0.0, 1.0)
            val d = ((a.x - a.from + 24) % 16) - 8
            val (u, v) = polar(105 + 58 * (ring(a.from) * (1 - f) + ring(a.x) * f), a.from % 16 + d * f)
            val x = u.roundToInt();
            val y = v.roundToInt()
            glow(x, y, 40, c); dot(x, y, 17, c); dot(x, y, 14, ink)
            if (enemy) {
                g.color = c; g.fillOval(x - 12, y - 7, 24, 14); dot(x, y, 5, ink)
            } else {
                val (b, e) = pos(a.x); val (h, k) = pos(a.from)
                val tx = g.transform; g.translate(x, y); g.rotate(
                    if (a.x == a.from) -PI / 2 else atan2(
                        e - k,
                        b - h
                    )
                ); g.color = c; g.fillPolygon(intArrayOf(14, -9, -4, -9), intArrayOf(0, 10, 0, -10), 4); g.transform =
                    tx
                if (s.shield > s.t) {
                    g.stroke = BasicStroke(2f); g.drawOval(x - 22, y - 22, 44, 44)
                }
            }
        }
        s.bots.forEachIndexed { i,b -> unit(b, if (b.stun > s.t) muted else if(i==3)Color(198,120,255) else red, true) }
        s.ghost?.let { unit(it, Color(174, 145, 255), false) }
        if(!ringMode && mode!="Demo" && mode!="Replay"){
            val (a, b) = pos(s.p.x)
            for (key in 0..3) {
                val target = screenExit(s, key) ?: continue
                val (u, v) = pos(target)
                val tx = g.transform
                g.translate((a + u) / 2, (b + v) / 2)
                dot(0, 0, 11, ink)
                g.rotate((key - 1) * PI / 2)
                g.color = mint; g.stroke = BasicStroke(2f)
                g.drawLine(-6, 0, 6, 0); g.drawLine(6, 0, 1, -5); g.drawLine(6, 0, 1, 5)
                g.transform = tx
            }
        }
        
        unit(s.p, if (s.dark > s.t) pale else mint, false)
        if(s.stage>0)for(i in s.cores){
            val (a,b)=pos(i)
            prismMark(s,i,a.roundToInt(),b.roundToInt())
        }
        g.translate(-480, 0)
        g.stroke = BasicStroke(1f); g.color = Color(56, 70, 85); g.drawLine(468, 42, 468, 866)
        badge(61,49,player.icon,19);text(cleanName(player.name,175),93,56,19,mint);text("F4   New player",292,56,18,gold)
        text("Nocturne", 39, 124, 60, pale, false, true)

        text(if(s.stage>0)"VAULT ${s.stage}/30    /    "+vaultNames[s.stage-1]+"    /    "+level.label else mode.uppercase() + "   /   L"+(level.ordinal+1)+" "+level.label+"   /   "+s.seed.toLong(), 42, 171, 17, mint)
        text("%06d".format(s.score), 42, 231, 47, pale)
        text("SCORE", 267, 228, 17, muted)
        text("SHIELDS", 42, 276, 18, gold)
        repeat(s.hp) { jewel(155 + it * 30, 269, mint, 7) }; text("ENERGY   " + s.energy, 272, 276, 18, mint)
        g.color = mint; g.fillRect(42, 294, s.energy * 38 / 10, 4)
        listOf("Echo     ·  20", "Veil        ·  30", "Scan     ·  15", "Shift      ·  20").forEachIndexed { i, t ->
            val x = 42 + i % 2 * 197;
            val y = 320 + i / 2 * 61
            g.color = Color(22, 37, 56); g.fillRoundRect(x, y, 185, 51, 13, 13)
            text(
                "${i + 1}   " + (if (s.cd[i] > s.t) "${ceil(s.cd[i] - s.t).toInt()}s" else t),
                x + 14,
                y + 33,
                19,
                if (s.cd[i] > s.t) muted else pale
            )
        }
        text("BRIDGE  ${s.band + 1}    /    SHIFT IN  %.1fs".format(s.shift - s.t), 42, 476, 17, gold)
        val win=mode=="Heist"&&s.end=="Heist complete"
 val action=if(s.stage>0){if(s.end=="Heist complete")"Vault map" else "Retry"}else if(!win)"New heist" else if(level==Level.EXPERT)"Restart at Easy" else "Next level"
 if(mode=="Ready"){
 text("Choose your level",42,522,24,pale,false,true)
 Level.entries.forEachIndexed{i,l->
 val x=42+i*129
 val on=level==l
 g.color=if(on)mint else Color(26,44,65)
 g.fillRoundRect(x,540,122,79,15,15)
 text("F${i+1}   "+l.label,x+61,572,20,if(on)ink else pale,true)
 text("${(100*l.speed).roundToInt()}% speed",x+61,602,16,if(on)ink else muted,true)
 }
 }else{
 if(s.stage>0){
    for(i in 0..1){
        val req=if(i==0)4 else 10
        val label=if(i==0)"Pulse" else "Ward"
        val status=if(s.stage<req)"LV $req" else if(s.special[i]>s.t)"${ceil(s.special[i]-s.t).toInt()}s" else "25"
        text("${5+i}    $label   /   $status",42+198*i,528,19,if(s.stage<req)muted else accent)
    }
 }else text("Signal log", 42, 524, 25, pale, false, true)
        (if(s.stage>0)s.hint().ifEmpty{listOf(if(s.cores.isEmpty())"Gate open. Escape at the top." else "Collect the unguarded prisms.","G   Defense guide")}else s.log.takeLast(3))
            .ifEmpty { if(boss(s.stage))listOf("Two waves. Collect 3 prisms in each.","Avoid the violet boss and red mines.") else listOf("Collect 3 prisms. Escape at the top.", "Space reverses  ·  S stops at the next node") }
            .forEachIndexed { i, t -> text(t, 42, 557 + i * 26, 16, muted) }
        }
        g.color = gold; g.fillRoundRect(42, 640, 380, 59, 12, 12)
        text(
            when (mode) {
                "Ready" -> "ENTER    Start heist"; "Paused" -> "ENTER    Resume"; else -> if (s.end != "") "ENTER    $action" else "ENTER    Pause"
            }, 232, 678, 23, ink, true
        )
        text(if(s.stage>0)"G   Defense guide              R   Retry vault" else "H   How to play      D   AI demo      R   Replay", 42, 738, 17, pale)
        text(if(s.stage>0)"B   Vault map     L   Scores     N   Exit to solo" else "P   Practice     L   Scores     N   New board", 42, 775, 17, pale)
        text("F11   Fullscreen    V   Viewer    M   " + if (sound) "Audio on" else "Muted", 42, 812, 17, muted)
        text(if (ringMode) "RING    Z in   X out" else "SCREEN    Arrows", 244, 866, 16, mint)
        if (s.queue >= 10) text(if (s.queue == 10) "INWARD QUEUED" else "OUTWARD QUEUED", 960, 897, 17, gold, true)
        else if(s.drive==11 || s.drive==13){
            val crossing=ring(s.p.x)!=ring(s.p.from) && s.t<s.p.at+s.p.period
            text((if(crossing)"BRIDGE EXIT   /   " else "")+if(s.drive==11)"CLOCKWISE" else "COUNTERCLOCKWISE",960,897,17,mint,true)
        }
        text("LOCAL BEST     " + (scores.firstOrNull() ?: 0), 42, 866, 17, gold)
        if (s.end != "" || mode == "Paused" || mode == "Scores") {
            g.color = Color(5, 13, 26, 240); g.fillRoundRect(661, 250, 598, 410, 28, 28)
            text(if(s.stage==30&&s.end=="Heist complete")"Campaign complete" else if (mode == "Scores") level.label+" top five" else if(win&&level==Level.EXPERT)"Expert cleared" else s.end.ifEmpty { mode }, 960, 340, 43, gold, true, true)
            if (mode == "Scores") {
                scores.take(5).ifEmpty { listOf(0) }.forEachIndexed { i, v ->
                    text(
                        "0${i + 1}      $v",
                        960,
                        399 + i * 42,
                        26,
                        pale,
                        true
                    )
                }; text("L   Close", 960, 632, 18, mint, true)
            } else {
                text(
                    "${s.score} points    /    ${3 - s.cores.size} prisms",
                    960,
                    442,
                    26,
                    pale,
                    true
                ); text(if(win)"Enter    /    $action" else "Press Enter to continue", 960, 545, 22, mint, true)
            }
        }
    }
}

