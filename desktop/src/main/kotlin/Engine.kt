import kotlin.math.*

val hoops = Array(96) { arrayOf(turn(it, 1), turn(it, -1)) }
val patterns = (0..15).flatMap { a ->
    (3..5).flatMap { b ->
        (3..5).map { c ->
            arrayOf(
                a,
                (a + b) % 16,
                (a + b + c) % 16,
                (a + b + c + 3) % 16
            )
        }
    }
}.toTypedArray()

class Graph(val adj: Array<Array<Int>>, val dist: Array<IntArray>)
class Spin(val r: Int, val step: Int, val at: Double)
class UnitState {
    var x: Int = 0
    var from: Int = 0
    var at: Double = 0.0
    var period: Double = 0.0
    var d: Int = 0
    var stun: Double = 0.0
    var until: Double = 0.0
}

class Vault {
    var booth=false
    var stage=0
    val aligned=DoubleArray(96)
    val disabled=DoubleArray(96)
    var wardUntil=0.0
    var phase=1
    var mines=mutableSetOf<Int>()
    val special=DoubleArray(2)
    var seed: Double = 0.0
    var p: UnitState = UnitState()
    var bots: Array<UnitState> = emptyArray()
    var ghost: UnitState? = null
    var map: Graph = Graph(emptyArray(), emptyArray())
    var bridges: Array<Array<Int>> = emptyArray()
    var cores: Array<Int> = emptyArray()
    var dots: Array<Int> = emptyArray()
    var t: Double = 0.0
    var shift: Double = 0.0
    var band: Int = 0
    var rot: Array<Int> = emptyArray()
    var spin: Spin? = null
    var trail: Array<Int> = emptyArray()
    var goal: Int? = null
    var queue: Int = 0
    var drive: Int = 0
    var turnUntil: Double = 0.0
    var score: Int = 0
    var energy: Int = 0
    var hp: Int = 0
    var end: String = ""
    var seen: Int = 0
    var last: Int = 0
    var shield: Double = 0.0
    var link: Double = 0.0
    var dark: Double = 0.0
    var reads: Int = 0
    var fooled: Int = 0
    var bluff: Boolean = false
    var switched: Boolean = false
    var next: Double = 0.0
    var counts: Array<Int> = emptyArray()
    var routes: Array<Array<Int>> = emptyArray()
    var forecast: Array<Array<Int>> = emptyArray()
    var cd: Array<Double> = emptyArray()
    var log: MutableList<String> = mutableListOf()
    var flashes: MutableList<Pair<Int, Double>> = mutableListOf()
}

const val SPEED = .175

fun ring(i: Int) = i / 16
fun turn(i: Int, n: Int) = 16 * ring(i) + (i + n + 16) % 16

fun direction(i: Int, j: Int) = when {
    ring(i) != ring(j) -> if (j > i) 2 else 0
    turn(i, 1) == j -> 1
    else -> 3
}


fun actor(x: Int): UnitState {
    val a: UnitState = UnitState()
    a.x = x; a.from = x; a.at = -1.0; a.d = -1; a.period = .3; a.stun = 0.0
    return a
}

fun layout(s: Vault): Graph {
    val adj = Array(96) { hoops[it].copyOf() }
    s.bridges.forEachIndexed { r, row ->
        for (k in row) {
            val x = r * 16 + k
            adj[x] = adj[x] + (x + 16)
            adj[x + 16] = adj[x + 16] + x
        }
    }
    val queue = IntArray(96)
    val distances = Array(96) { start ->
        val cost = IntArray(96) { 999 }
        var head = 0;
        var tail = 1; queue[0] = start; cost[start] = 0
        while (head < tail) {
            val i = queue[head++]
            for (j in adj[i]) if (cost[j] == 999) {
                cost[j] = cost[i] + 1; queue[tail++] = j
            }
        }
        cost
    }
    return Graph(adj, distances)
}


fun fresh(seed: Double = 1.0, memory: Array<Int> = arrayOf(1, 1, 1, 1)): Vault {
    var z = seed
    fun pick(n: Int): Int {
        z = (z * 1664525 + 1013904223) % 4294967296.0; return (z / 4294967296.0 * n).toInt()
    }

    val s: Vault = Vault()
    s.seed = seed; s.bridges = Array(5) { patterns[pick(patterns.size)].copyOf() }
    s.cores = arrayOf(2 + pick(5), 44 + pick(4), 84 + pick(4))
    s.dots = (0..95).filter { it % 5 == 1 && it !in s.cores }.toTypedArray()
    s.p = actor(72); s.bots = arrayOf(actor(28), actor(51), actor(93)); s.t = 0.0
    s.ghost = null; s.goal = null; s.drive = -1; s.queue = -1; s.hp = 3; s.energy = 80; s.score = 0
    s.counts = memory.copyOf(); s.seen = 72; s.last = 1; s.shield = 3.0; s.link = 0.0; s.dark = 0.0
    s.fooled = 0; s.routes = Array(3) { emptyArray() }; s.cd = Array(4) { 0.0 }; s.end = ""; s.next = 0.0
    s.trail = emptyArray(); s.shift = 7.0; s.band = pick(5); s.rot = Array(5) { 0 }; s.spin = null
    s.reads = 0; s.bluff = false; s.switched = false; s.forecast = emptyArray()
    s.map = layout(s); return s
}

fun note(s: Vault, msg: String) {
    s.log.add("%.1f  %s".format(s.t, msg))
}


fun path(s: Vault, start: Int, target: Int, limit: Int = 96, avoid: Int = -1): Array<Int> {
    var x = start
    val result = mutableListOf(start)
    while (x != target && result.size <= limit) {
        x = s.map.adj[x].filter { result.size > 1 || it != avoid }.minBy { s.map.dist[it][target] }
        result.add(x)
    }
    return result.toTypedArray()
}


fun spin(s: Vault, r: Int, step: Int) {
    s.rot[r] += step; s.spin = Spin(r, step, s.t)
    s.bridges[r] = s.bridges[r].map { (it + step + 16) % 16 }.toTypedArray()
    s.map = layout(s)
    note(s, "Ring " + (r + 1) + (if (step < 0) " reversed" else " advanced") + " · bridges rerouted")
}


fun power(s: Vault, i: Int): Boolean {
    val cost = intArrayOf(20, 30, 15, 20).getOrNull(i) ?: return false
    if (s.end != "" || s.energy < cost || s.t < s.cd[i]) return false
    s.energy -= cost; s.cd[i] = s.t + intArrayOf(5, 8, 6, 4)[i]
    when (i) {
        0 -> {
            s.ghost = actor(s.p.x).also { it.d = s.p.d; it.until = s.t + 5 }; note(s, "Echo launched · hunters split")
        }

        1 -> {
            s.dark = s.t + 3; note(s, "Veil active · last signal frozen")
        }

        2 -> {
            s.link = s.t + 4; s.reads++; s.switched = false; s.bluff = (s.seed + s.reads + s.fooled) % 3 != 0.0
            s.forecast = Array(s.bots.size) { j -> path(s, s.bots[j].x, s.routes.getOrNull(j)?.lastOrNull() ?: s.seen, 6) }
            note(s, "Oracle noticed your scan · watch for a feint")
        }

        3 -> {
            if(s.stage>0)s.suppress(3)
            spin(s, s.band, -2); s.shift = s.t + cadence(s.stage); s.band = (s.band + 2) % 5
        }
    }
    return true
}

data class Prediction(val x: Int, val confidence: Int, val choice: Int)

fun predict(s: Vault): Prediction {
    var x = s.seen;
    var last = s.last;
    var confidence = 0;
    var choice = 0
    repeat(5) {
        val choices = s.map.adj[x].filter { direction(x, it) != (last + 2) % 4 }
        fun weight(v: Int) = s.counts[direction(x, v)] + if (direction(x, v) == last) 1 else 0
        val j = choices.maxBy { weight(it) }
        if (choices.size > 1 && confidence == 0) {
            confidence = (100.0 * weight(j) / choices.sumOf { weight(it) }).roundToInt(); choice = direction(x, j)
        }
        last = direction(x, j); x = j
    }
    return Prediction(x, confidence, choice)
}


fun move(a: UnitState, x: Int, t: Double, period: Double) {
    a.d = direction(a.x, x); a.from = a.x; a.x = x; a.at = t; a.period = period
}


fun polar(r: Double, k: Double) = arrayOf(480 + r * sin(k * PI / 8), 455 - r * cos(k * PI / 8) * .942)

fun pos(i: Int) = polar(105.0 + ring(i) * 58, (i % 16).toDouble())

fun screenExit(s: Vault, key: Int): Int? {
    if (key !in 0..3) return null
    val i = s.p.x
    // Use the tangent at the junction, not the chord to the next point.
    // Assign perpendicular axes to orbit and bridge even at 45 degrees.
    val sector = i % 16
    val outward = when (sector) {
        15, 0, 1 -> 0
        in 2..5 -> 1
        in 6..9 -> 2
        else -> 3
    }
    val local = (outward - key + 6) % 4
    return s.map.adj[i].find { direction(i, it) == local }
}


fun backKey(p: UnitState): Int {
    val (x, y) = pos(p.from); val (u, v) = pos(p.x)
    return if (abs(x - u) > abs(y - v)) {
        if (x > u) 1 else 3
    } else if (y > v) 2 else 0
}


fun reverseShip(s: Vault) {
    val p = s.p
    if (p.from == p.x) return
    s.goal = null; s.queue = -1
    if (s.t < p.at + p.period) {
        val elapsed = s.t - p.at
        val old = p.x; p.x = p.from; p.from = old
        p.at = s.t - (p.period - elapsed); p.d = direction(p.from, p.x)
        s.trail = s.trail.drop(1).toTypedArray()
    } else {
        if (p.from !in s.map.adj[p.x]) return
        move(p, p.from, s.t, SPEED)
    }
    s.drive = if (s.drive >= 10) {
        if (p.d % 2 == 1) 10 + p.d else s.drive
    } else backKey(p) xor 2
}


fun steer(s: Vault, key: Int) {
    val p = s.p
    if (p.from != p.x && s.t < p.at + p.period && (screenExit(
            s,
            key
        ) == p.from || (p.from !in s.map.adj[p.x] && key == backKey(p)))
    ) {
        reverseShip(s); s.drive = key; return
    }
    s.goal = null
    s.queue = key; s.turnUntil = s.t + .45
}

// Ring commands retain the angular heading across a single bridge.
fun orbit(s: Vault, d: Int) {
    val p = s.p
    s.goal = null
    val moving = p.from != p.x && s.t < p.at + p.period
    // A bridge is one crossing. Repeating the same turn must not queue another.
    if (moving && ring(p.from)!=ring(p.x)) {
        if (d==1 || d==3) {
            s.drive=10+d
        } else if (d!=p.d) {
            val heading=if(s.drive==13)13 else 11
            reverseShip(s)
            s.drive=heading
        }
        s.queue=-1
        return
    }
    if (moving && (p.d xor 2) == d) {
        reverseShip(s)
        if (d % 2 == 1) s.drive = 10 + d
        return
    }
    if (d % 2 == 1) {
        if(s.drive==10+d && s.queue>=10)return
        s.drive = 10 + d
        s.queue = -1
    } else {
        if (ring(p.x) == (if (d == 0) 0 else 5)) {
            note(s, "Already at the edge"); return
        }
        if (s.drive in 0..3) s.drive = if (p.d % 2 == 1) 10 + p.d else -1
        if(s.drive<0 && s.map.adj[p.x].none{direction(p.x,it)==d}){
            val row=s.bridges[ring(p.x)-(if(d==0)1 else 0)]
            val cw=row.minOf{(it-p.x%16+16)%16}
            val ccw=row.minOf{(p.x%16-it+16)%16}
            s.drive=if(cw<=ccw)11 else 13
        }
        if(s.drive<0)s.drive=if(p.d==3)13 else 11
        s.queue = 10 + d
    }
}

fun advancePlayer(s: Vault) {
    val p = s.p;
    val t = s.t
    if (t + 1e-8 < p.at + p.period) return
    if(s.mines.remove(p.x) && t>=s.shield){
        s.energy=max(0,s.energy-20)
        note(s,"Mine triggered · 20 energy drain")
    }
    if (p.x in s.dots) {
        s.dots = s.dots.filter { it != p.x }.toTypedArray(); s.energy = min(100, s.energy + 14); s.score += 20
    }
    if (p.x in s.cores && s.missing(p.x).isEmpty()) {
        s.cores = s.cores.filter { it != p.x }.toTypedArray(); s.score += 500; s.energy = min(100, s.energy + 20)
        s.flashes.add(p.x to t)
        if(boss(s.stage)&&s.phase==1&&s.cores.isEmpty()){
            s.phase=2
            s.cd.fill(0.0);s.special.fill(0.0)
            s.aligned.fill(0.0);s.disabled.fill(0.0);s.wardUntil=0.0
            s.ghost=null;s.dark=0.0;s.link=0.0
            val choices=(0..95).filter{it !in s.mines && it !in s.dots && it !in listOf(p.x,72,80)}
            s.cores=Array(3){r->choices.filter{ring(it)/2==r}.maxBy{s.map.dist[p.x][it]}}
            for(r in 0..4)spin(s,r,if(r%2==0)2 else -2)
            s.energy=100
            note(s,"Phase 2 · new prisms · energy full")
        }else note(s, if (s.cores.isEmpty()) "Exit unlocked · twelve o’clock" else "Prism secured · +500")
    }
    if (s.cores.isEmpty() && p.x == 80) {
        s.end = "Heist complete"; s.score += if(s.booth) 1000 else ceil((90 - t) * 20).toInt(); return
    }
    if (s.goal == p.x) {
        s.goal = null; p.d = -1; s.queue = -1
    }
    val adj = s.map.adj[p.x]
    var next = s.goal?.let { path(s, p.x, it, 1)[1] }
    if (s.goal == null) {
        if (s.queue >= 10) {
            next = adj.find { direction(p.x, it) == s.queue - 10 }
            if (next != null) s.queue = -1
            else if (s.drive < 0) {
                note(s, "Glide first to find a bridge"); s.queue = -1
            }
        } else if (s.queue >= 0) {
            val candidate = screenExit(s, s.queue)
            if (candidate != null) {
                next = candidate; s.drive = s.queue; s.queue = -1
            } else if (t >= s.turnUntil || s.drive < 0) s.queue = -1
        }
        if (next == null && s.drive >= 0) {
            next = adj.find { direction(p.x, it) == (if (s.drive >= 10) s.drive - 10 else p.d) }
            if (next == null) s.drive = -1
        }
    }
    if (next != null) {
        if (t >= s.dark && adj.size > 2) s.counts[direction(p.x, next)]++
        s.trail = (arrayOf(p.x) + s.trail).take(4).toTypedArray()
        move(p, next, t, SPEED)
    }
}

fun hunt(s: Vault, i: Int, b: UnitState, pred: Prediction) {
    val t = s.t
    val dist = s.map.dist
    val lure = s.ghost != null && i < max(1, 2 - s.fooled)
    val guard = s.cores.minByOrNull { dist[pred.x][it] } ?: 80
    val feint = i == 1 && s.bluff && t > s.link - 3 && t < s.link
    val normal = when {
        lure -> s.ghost!!.x
        i==3 -> if(s.cores.isEmpty())80 else path(s,pred.x,guard,2+chapter(s.stage)).last()
        i==0 && s.stage>=7 && pred.confidence>45 -> pred.x
        i==2 && s.stage>=19 && s.cores.isNotEmpty() -> guard
        i == 0 -> s.seen
        i == 1 -> pred.x
        s.shift - t < 2 -> s.bridges[s.band].map { 16 * s.band + (it + 1) % 16 }.minBy { dist[it][s.seen] }
        dist[b.x][guard] > 3 -> guard
        else -> pred.x
    }
    val target = if (!feint) normal else if (guard == normal) s.seen else guard
    if (feint && target != normal) s.switched = true
    var route = path(s, b.x, target, 6, b.from)
    if (route.size == 1) route = route + turn(b.x, 1)
    s.routes[i] = route
    move(b, route[1], t, doubleArrayOf(.45, .475, .5,.425)[i] - s.stage*.003)
    if (i == 1 && t >= s.next && s.link == 0.0) {
        val name = arrayOf("inward", "clockwise", "outward", "counterclockwise")[pred.choice]
        note(
            s, when {
                lure -> "Oracle pursuing echo"
                pred.confidence > 0 -> "Oracle predicts $name · " + pred.confidence + "%"
                else -> "Oracle tracking your signal"
            }
        )
        s.next = t + 2
    }
}

fun hit(a: UnitState, b: UnitState, t: Double) =
    (a.x == b.x && t >= max(a.at + a.period * .65, b.at + b.period * .65)) ||
            (a.from == b.x && b.from == a.x && a.at <= b.at + b.period && b.at <= a.at + a.period)


fun step(s: Vault) {
    if (s.end != "") return
    s.t = round((s.t + .025) * 1000) / 1000
    val t = s.t
    if(s.stage>0 && (t*40).roundToInt()%8==0)s.energy=min(100,s.energy+1)
    if (t >= 90) {
        s.end = "Time expired"; return
    }
    if (t >= s.shift) {
        spin(s, s.band, 1); s.band = (s.band + 2) % 5; s.shift = t + cadence(s.stage)
    }
    if (s.link > 0 && t >= s.link) {
        note(s, if (s.switched) "Scan ended · Oracle changed its target" else "Scan ended · no feint")
        s.link = 0.0; s.bluff = false
    }
    advancePlayer(s)
    if (s.end != "") return
    if (t >= s.dark) {
        s.seen = s.p.x; s.last = if (s.p.d < 0) 1 else s.p.d
    }
    s.ghost?.let { g ->
        if (t >= g.until) s.ghost = null
        else if (t + 1e-8 >= g.at + g.period) move(
            g,
            s.map.adj[g.x].find { direction(g.x, it) == g.d } ?: turn(g.x, 1),
            t,
            SPEED
        )
    }
    val pred = predict(s)
    for (i in s.bots.indices) {
        val b = s.bots[i]
        if (t < b.stun) continue
        if (t > 1.5 && t >= b.at + b.period) hunt(s, i, b, pred)
        if (s.ghost?.let { hit(it, b, t) } == true) {
            s.ghost = null; s.fooled++; s.score += 150; b.stun = t + 2; note(s, "Echo intercepted · +150"); continue
        }
        if (t >= s.shield && hit(s.p, b, t)) {
            s.hp--; s.shield = t + 3; note(s, "Signal hit · shield lost")
            if (s.hp == 0) {
                s.end = "Signal lost"; return
            }
            s.p = actor(72); s.drive = -1; s.goal = null; s.queue = -1; s.trail = emptyArray(); s.energy =
                max(35, s.energy); break
        }
    }
}


fun pilot(s: Vault) {
    val dist = s.map.dist[s.p.x]
    if (s.t > 2 && s.t < 2.1) power(s, 2)
    if (s.t > 4 && s.bots.any { dist[it.x] < 4 }) power(s, 0)
    if (s.t > 8 && s.t < 8.1) power(s, 3)
    if (s.t > 11 && s.t < 11.1) power(s, 1)
    if (s.goal == null) s.goal = s.cores.minByOrNull { dist[it] } ?: 80
}





