import com.badlogic.gdx.*
import com.badlogic.gdx.Input.Keys.*
import com.badlogic.gdx.backends.lwjgl3.*
import com.badlogic.gdx.graphics.*
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.badlogic.gdx.utils.*
import com.badlogic.gdx.utils.viewport.FitViewport
import com.badlogic.gdx.math.Vector2
import java.awt.image.DataBufferInt
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.*
import org.lwjgl.glfw.GLFW.*
import org.lwjgl.glfw.GLFWGamepadState

        enum class Level(val label:String,val speed:Float,val scoreKey:String){
 EASY("Easy",.55f,"easyTop"), NORMAL("Normal",.75f,"normalTop"), EXPERT("Expert",1f,"top")
}
fun verify() {
 checkBooth()
 checkCampaign()
 checkBriefing()
 checkBridges()
 checkMatches()
 val sample=Pilot("Nova",2)
 val legacy=loadRecords("500,250")
 val records=(legacy+Record(sample,3250,18.5)).ranked()
 check(loadRecords(records.encode())==records)
 val ui=GameWindow(null)
 ui.openLobby(false);ui.lobbyClick(1100,420);ui.key(F2);ui.key(ENTER)
 check(ui.level==Level.NORMAL&&ui.player.icon==2&&!ui.lobby)
 ui.key(F4);ui.key(ESCAPE);check(!ui.lobby)
 ui.dial.welcome(sample,Level.EASY,false,true,false)
 ImageIO.write(ui.dial.image,"png",File("build/welcome.png"))
 ui.dial.ranking(sample,Level.EASY,records)
 ImageIO.write(ui.dial.image,"png",File("build/leader.png"))
 println("Profile, legacy score round trip and lobby checks passed")
 val test=GameWindow(null)
 for(l in Level.entries){
 test.start("Ready",1.0)
 test.key(F1+l.ordinal)
 check(test.level==l)
 test.key(RIGHT)
 repeat(3){step(test.s);test.tick++}
 test.key(LEFT)
 val destination=test.s.p.x
 test.start("Ready",2.0)
 test.key(F1)
 test.key(R)
 check(test.level==l)
 repeat(4){i->test.tape[i]?.forEach{test.command(it)};step(test.s)}
 check(test.s.p.x==destination)
 test.start("Heist",1.0)
 test.s.end="Heist complete"
 test.key(ENTER)
 check(test.level.ordinal==(l.ordinal+1)%3)
 }
 println("3 level selections, replays, progression and restart passed")
    val game = GameWindow(null)
    game.mode = "Practice"
    for (i in 0..95) {
        for (d in listOf(1, 3)) {
            val a = fresh(); a.p = actor(i); orbit(a, d); advancePlayer(a)
            check(a.p.x == turn(i, if (d == 1) 1 else -1))
            a.t = .06; orbit(a, d xor 2); check(a.p.x == i)
        }
        val v = fresh(); v.p = actor(i)
        for (j in v.map.adj[i]) {
            val p = actor(i); move(p, j, 0.0, SPEED)
            val k = (0..3).single { screenExit(v, it) == j }
            val (a, b) = pos(i); val (u, w) = pos(j)
            check(listOf(b - w, u - a, w - b, a - u)[k] > 0)
            v.p = p; v.t = .05; v.drive = (k + 1) % 4; steer(
                v,
                (0..3).single { screenExit(v, it) == i }); check(v.p.x == i)
            v.p = actor(i)
        }
    }
    game.key(H); check(game.help)
    game.key(RIGHT); check(game.page == 1)
    game.key(LEFT); check(game.page == 0)
    game.key(H); check(!game.help)
    game.ringMode = true
    game.key(RIGHT); game.key(Z)
    game.s.shield = 99.0; repeat(120) { step(game.s) }
    check(ring(game.s.p.x) == 3 && game.s.p.d == 1)
    game.key(X); repeat(120) { step(game.s) }
    check(ring(game.s.p.x) == 4)
    for (page in 0..3) {
        game.dial.guide(page, true)
        ImageIO.write(game.dial.image, "png", File("build/guide$page.png"))
    }
    println("All 96 nodes, ring reversals, screen directions and bridge inputs passed")
    var wins = 0
    for (i in 1..100) {
        val v = fresh(i.toDouble())
        check(v.map.dist.all { row -> row.all { it < 96 } })
        while (v.end == "") {
            pilot(v); step(v)
        }
        if (v.end == "Heist complete") wins++
        if (i == 1) check(v.end == "Heist complete" && v.t == 7.425)
    }
    val v = fresh(); steer(v, 1); repeat(3) { step(v) }
    val old = v.p.x; check(old != 72); steer(v, 3); check(v.p.x == 72 && v.p.from == old)
    reverseShip(v); check(v.p.x == old)
    println("100 connected boards, $wins demo wins, both reversal checks passed")
    ImageIO.write(
        Dial().apply { draw(fresh(918235.0), "Ready", false, emptyList(), true) }.image,
        "png",
        File("preview.png")
    )
}

fun main(args: Array<String>) {
    if ("--verify" in args) {
        verify(); return
    }
    val smoke = args.firstOrNull { it.startsWith("--smoke=") }?.substringAfter("=")?.let { File(it) }
    try {
        Lwjgl3Application(GameWindow(smoke), Lwjgl3ApplicationConfiguration().apply {
            setTitle("Nocturne  /  Neural Heist")
            val width = min(1280, (Lwjgl3ApplicationConfiguration.getDisplayMode().height * .84 * 1440 / 910).toInt())
            setWindowedMode(width, width * 910 / 1440); setForegroundFPS(60); useVsync(true)
        })
    } catch (t: Throwable) {
        smoke?.writeText(t.stackTraceToString()); throw t
    }
}

class GameWindow(val smoke: File?, val host: GameWindow? = null) : ApplicationAdapter() {
    val dial = Dial()
    val vp = FitViewport(1440f, 910f)
    val pixels = BufferUtils.newIntBuffer(1440 * 910)
    lateinit var tex: Texture
    lateinit var batch: SpriteBatch
    lateinit var shader: ShaderProgram
    var s = fresh(newSeed())
    fun newSeed() = kotlin.random.Random.nextInt(1, Int.MAX_VALUE).toDouble()
    var viewer = false;
    var boothMode=false
    val filming=smoke?.name=="capture.txt"
    var frameNo=0
    var audienceSeen=false
    val event=Booth(save={b->
        if(smoke==null)b.stored=runCatching{
            prefs.putString("eventDay",b.day.toString()).putInteger("eventNumber",b.count)
                .putString("eventScores",b.rows.encode()).flush()
        }.isSuccess
    })
    fun joinBooth(){
        match?.arena?.g?.dispose();match=null
        mapOpen=false;briefing=null;editing=false;lobby=false;help=false;board=false
        boothMode=true;event.begin()
    }
    var mode = "Ready"
    var page = 0
    var ringMode = true
    fun selectMode(ring: Boolean) {
        if (ringMode != ring) {
            ringMode = ring
            if (mode == "Practice" || mode == "Heist") input(9)
            runCatching { prefs.putBoolean("ringControls", ringMode).flush() }
        }
    }

    var help = false
    var board = false
    var paused = false
    var sound = true
    var elapsed = 0f
    var tick = 0
    var match:Match?=null
 var format=Format.SOLO
 var second=false
 var first=Pilot()
 var setupRing=true
 var firstRing=true
 fun changeFormat(f:Format){
 if(second){draft=first;setupRing=firstRing;second=false}
 format=f
 }
 fun matchKey(k:Int){
 val m=match?:return
 when{
 k==F4->openLobby(true)
 k==F11->if(Gdx.graphics.isFullscreen)Gdx.graphics.setWindowedMode(1080,683) else Gdx.graphics.setFullscreenMode(Gdx.graphics.displayMode)
 m.result!=""&&k==ENTER->{m.arena.g.dispose();match=Match(m.kind,m.names,m.level,newSeed(),m.rings.copyOf())}
 m.result==""->m.key(k)
 }
 }
 var mapOpen=false
 var selectedVault=1
 var cleared=0
 var localOnly=false
 val progress=mutableMapOf<String,Int>()
 fun progressKey()="vault."+player.name.lowercase()
 fun showMap(){
 val id=progressKey()
 cleared=progress.getOrPut(id){runCatching{prefs.getInteger(id,0)}.getOrDefault(0).coerceIn(0,30)}
 selectedVault=min(30,cleared+1)
 mapOpen=true
 }
 fun saveEscape(){
 if(s.stage<=cleared)return
 cleared=s.stage;progress[progressKey()]=cleared
 localOnly=runCatching{prefs.putInteger(progressKey(),cleared).flush()}.isFailure
 }
 fun launchVault(n:Int){
 if(n !in 1..min(30,cleared+1))return
 start("Campaign",1.0);s=stage(n);selectedVault=n
 }
 var lobby=false
 var switching=false
 var editing=false
 var replaceName=false
 var player=Pilot()
 var draft=Pilot()
 var selected=Level.EASY
 var viewing=Level.EASY
 val records=mutableMapOf<Level,List<Record>>()
 fun rows(l:Level)=records.getOrPut(l){runCatching{loadRecords(prefs.getString(l.scoreKey))}.getOrDefault(emptyList())}
 fun openLobby(change:Boolean){
 second=false;format=match?.kind?:Format.SOLO;lobby=true; switching=change; editing=false; help=false;board=false
 setupRing=ringMode
 draft=if(change)Pilot() else player
 selected=if(change)Level.EASY else level
 }
 var seenPilots:MutableSet<String>?=null
 var briefing:Pilot?=null
 fun confirmBriefing(){
 val pilot=briefing?:return
 briefing=null
 seenPilots?.add(pilot.name.lowercase())
 runCatching{prefs.putString("briefedPilots",seenPilots.orEmpty().joinToString("|")).flush()}
 accept()
 }
 fun accept(){
 val chosen=draft.copy(name=draft.name.trim().ifBlank{"Guest"})
 if(seenPilots?.contains(chosen.name.lowercase())==false){
 editing=false
 briefing=chosen
 return
 }
 if(format!=Format.SOLO&&format!=Format.CAMPAIGN&&!second){
 first=chosen;firstRing=setupRing;setupRing=ringMode;second=true;editing=false;draft=Pilot("Player 2",(first.icon+1)%4);return
 }
 player=if(second)first else chosen
 match?.arena?.g?.dispose()
 match=if(second)Match(format,listOf(first,chosen),selected,newSeed(),booleanArrayOf(firstRing,setupRing))else null
 if(!second){ringMode=setupRing;runCatching{prefs.putBoolean("ringControls",ringMode).flush()}}
 second=false
 choose(selected)
 runCatching{prefs.putString("pilot",player.name).putInteger("icon",player.icon).flush()}
 lobby=false;editing=false;tape.clear()
 start("Ready",newSeed())
 if(format==Format.CAMPAIGN)showMap()
 }
 fun lobbyClick(x:Int,y:Int){
 editing=false
 when{
 x in 435..722 && y in 31..98->joinBooth()
 x in 64..717 && y in 717..775->changeFormat(Format.entries[(x-64)/132])
 x in 810..1332 && y in 238..314->{editing=true;replaceName=true}
 x in 810..1332 && y in 379..463->draft=draft.copy(icon=(x-810)/134)
 x in 810..1332 && y in 536..630->selected=Level.entries[(x-810)/178]
 x in 960..1332 && y in 646..704->setupRing=x<1146
 x in 810..1332 && y in 751..821->accept()
 x in 50..280 && y>817->key(H)
 x in 281..600 && y>817->key(L)
 }
 }
 var level=Level.EASY
 var savedLevel=level
 fun choose(l:Level){
 level=l
 scores=rows(l).map{it.points}
 }
 var savedSeed = s.seed
    var tape = mutableMapOf<Int, MutableList<Int>>()
    var scores = listOf<Int>()
    val prefs by lazy { Gdx.app.getPreferences("NocturneLocal") }
    var effect: com.badlogic.gdx.audio.Sound? = null
    override fun create() {
        if(host==null&&smoke==null)runCatching{
            if(prefs.getString("eventDay")==event.day.toString()){
                event.rows=loadRecords(prefs.getString("eventScores")).ranked()
                event.count=prefs.getInteger("eventNumber",0)
            }
        }.onFailure{event.stored=false}
        if(smoke==null)seenPilots=runCatching{prefs.getString("briefedPilots").split("|").filter{it.isNotBlank()}.toMutableSet()}.getOrElse{mutableSetOf()}
        ringMode = true
        player=runCatching{Pilot(prefs.getString("pilot","Guest").filter(::validChar).take(12),prefs.getInteger("icon",0).coerceIn(0,3))}.getOrDefault(Pilot())
        choose(level)
        effect = runCatching {
            val n = 4800
            val data = java.nio.ByteBuffer.allocate(44 + n * 2).order(java.nio.ByteOrder.LITTLE_ENDIAN)
            data.put("RIFF".toByteArray()).putInt(36 + n * 2).put("WAVEfmt ".toByteArray()).putInt(16).putShort(1)
                .putShort(1).putInt(48000).putInt(96000).putShort(2).putShort(16).put("data".toByteArray())
                .putInt(n * 2)
            repeat(n) { data.putShort((sin(it * .12) * 12000 * (1 - it.toDouble() / n).pow(3)).toInt().toShort()) }
            val f =
                File.createTempFile("chime", ".wav"); f.deleteOnExit(); f.writeBytes(data.array()); Gdx.audio.newSound(
            Gdx.files.absolute(f.path)
        )
        }.getOrNull()
        sound = effect != null
        tex = Texture(1440, 910, Pixmap.Format.RGBA8888); tex.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        )
        shader = ShaderProgram(
            "attribute vec4 a_position; attribute vec2 a_texCoord0; uniform mat4 u_projTrans; varying vec2 uv; void main(){uv=a_texCoord0;gl_Position=u_projTrans*a_position;}",
            "varying vec2 uv;uniform sampler2D u_texture;void main(){vec3 c=texture2D(u_texture,uv).bgr;vec2 p=uv-vec2(.5);gl_FragColor=vec4(c*(1.04-.14*dot(p,p)),1.);}"
        )
        check(shader.isCompiled) { shader.log }; batch = SpriteBatch(10, shader)
        if (host != null) return
        Gdx.input.inputProcessor = object : InputAdapter() {
            override fun keyTyped(character:Char):Boolean{
 if(lobby && editing && !help && !board && validChar(character)){
 val base=if(replaceName)"" else draft.name
 draft=draft.copy(name=(base+character).take(12));replaceName=false
 }
 return true
 }
            override fun keyDown(keycode: Int): Boolean {
                key(keycode); return true
            }

            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                val p = vp.unproject(Vector2(screenX.toFloat(), screenY.toFloat()))
                // Java2D and our hit boxes use top-left coordinates.
                p.y=vp.worldHeight-p.y
                if(p.x !in 0f..1440f || p.y !in 0f..910f)return false
                if(boothMode){event.click(p.x.toInt(),p.y.toInt());return true}
                if(help&&page==4){help=false;page=0;return true}
                if (help) {
                    when {
                        p.y in 125f..199f -> page = ((p.x - 40) / 340).toInt().coerceIn(0, 3)
                        p.y > 800 && p.x > 1120 -> help = false
                        p.y > 800 && p.x < 320 -> page = (page + 3) % 4
                        p.y > 800 && p.x < 650 -> page = (page + 1) % 4
                        page == 0 && p.y in 225f..740f -> if(lobby) setupRing=p.x<720 else selectMode(p.x<720)
                    }
                    return true
                }
                if (board) {
                    if(p.y in 190f..260f && p.x in 135f..1303f)viewing=Level.entries[((p.x-135)/395).toInt()] else if(p.y>790)board=false; return true
                }
                if(briefing!=null){
                    if(p.y in 736f..820f){
                        if(p.x in 775f..1260f)confirmBriefing()
                        else if(p.x in 180f..685f)key(H)
                    }
                    return true
                }
                if(lobby){lobbyClick(p.x.toInt(),p.y.toInt());return true}
 if(match!=null){
 if(p.y<63&&p.x>1230||p.y in 650f..710f&&p.x in 510f..930f&&(match!!.ready||match!!.pause||match!!.result!=""))key(F4)
 else if(p.y<63)key(ENTER)
 else if(match!!.ready||match!!.pause||match!!.result!=""){if(p.y in 582f..643f&&p.x in 473f..967f)key(ENTER)}
 else match!!.click(p.x.toInt(),p.y.toInt())
 return true
 }
 if(mapOpen){
 if(p.x in 920f..1360f && p.y in 590f..638f){key(G);return true}
 val x=p.x.toInt();val y=p.y.toInt()
 if(y in 236..751 && x in 296..877){
 val n=1+(y-236)/108*6+(x-296)/97
 if(n<=min(cleared+1,30))selectedVault=n
 }
 if(x in 943..1339&&y in 649..718)key(ENTER)
 if(x>1200&&y<120)key(ESCAPE)
 return true
 }
 if (p.x < 460) {
 if(s.stage>0 && p.y in 500f..548f){key(if(p.x<230)NUM_5 else NUM_6);return true}
 if(s.stage>0 && p.y in 710f..790f){
    key(if(p.y<751) {if(p.x<260)G else R} else if(p.x<180)B else if(p.x<282)L else N)
    return true
 }
 if(p.y in 20f..75f)key(F4)
 if(p.y in 837f..896f)key(if(p.x<220)L else C)
 if(p.y in 789f..835f)key(if(p.x<183)F11 else if(p.x<303)V else M)
                    if(mode=="Ready" && p.y in 540f..620f && p.x in 42f..422f)key(F1+((p.x-42)/129).toInt().coerceIn(0,2))
                    if (p.y in 640f..700f) key(ENTER)
                    if (p.y in 710f..751f) key(if (p.x < 206) H else if (p.x < 338) D else R)
                    if (p.y in 752f..788f) key(if (p.x < 159) P else if (p.x < 271) L else N)
                    if (p.y in 320f..436f) key(NUM_1 + (if (p.x < 235) 0 else 1) + (if (p.y < 380) 0 else 2))
                } else {
                    val target = (0..95).minBy { val (a, b) = pos(it); hypot(a + 480 - p.x, b - p.y) }
                    val (a, b) = pos(target); if (hypot(a + 480 - p.x, b - p.y) < 32) input(100 + target)
                }
                return true
            }
        }
        if(filming){openLobby(false);setupRing=true}
        else if (smoke != null){match=Match(Format.RACE,listOf(Pilot("Nova"),Pilot("Orion",1)),Level.NORMAL,1.0);key(ENTER);key(D);key(LEFT)} else openLobby(false)
    }

    fun start(m: String, seed: Double) {
        mapOpen=false;mode = m; s = fresh(seed); tick = 0; elapsed = 0f; paused = false; help = false; board = false
        if (m == "Heist" || m == "Practice") {
            savedLevel=level; savedSeed = seed; tape.clear()
        }
    }

    fun command(k: Int) {
        when (k) {
            in 0..3 -> steer(s, k)
            4 -> reverseShip(s)
            9 -> {
                s.drive = -1; s.queue = -1; s.goal = null
            }

            in 10..13 -> orbit(s, k - 10)
            in 5..8 -> power(s, k - 5)
            else -> {
                s.goal = k - 100; s.drive = -1; s.queue = -1
            }
        }
    }

    fun input(k: Int) {
        if (mode == "Ready") start("Heist", s.seed)
        if(mode=="Campaign"){if(!paused&&s.end=="")command(k);return}
        if (paused || s.end != "" || mode == "Demo" || mode == "Replay") return
        tape.getOrPut(tick) { mutableListOf() }.add(k); command(k)
    }

    fun key(k: Int) {
 if(boothMode){
    if(k==ESCAPE){
        if(event.active)event.finish() else {event.trial.record(event,false);event.trial.enabled=false;event.resetRound();boothMode=false;openLobby(false)}
        return
    }
    if(k!=V&&k!=F11){event.key(k);return}
 }
 if(briefing!=null&&!help){
 when(k){
 ENTER->confirmBriefing()
 H->{page=0;help=true}
 ESCAPE->briefing=null
 }
 return
 }
 if(board){
 when(k){
 LEFT,RIGHT->viewing=Level.entries[(viewing.ordinal+if(k==LEFT)2 else 1)%3]
 L,ESCAPE,ENTER->board=false
 }
 return
 }
 if(!lobby&&match!=null){matchKey(k);return}
 if(lobby&&!help){
 if(!editing && (k==B||k==F8)){event.trial.enabled=k==F8;event.trial.repeat=false;joinBooth();return}
 if(editing){
 when(k){
 BACKSPACE->{draft=draft.copy(name=if(replaceName)"" else draft.name.dropLast(1));replaceName=false}
 ENTER->editing=false
 ESCAPE,TAB->editing=false
 else->if(k in F1..F3){selected=Level.entries[k-F1];editing=false}
 }
 return
 }
 when(k){
 ENTER->accept()
 C->setupRing=!setupRing
 UP,DOWN->selected=Level.entries[(selected.ordinal+if(k==UP)2 else 1)%3]
 M->changeFormat(Format.entries[(format.ordinal+1)%Format.entries.size])
 ESCAPE->if(second){draft=first;setupRing=firstRing;second=false}else if(switching)lobby=false
 TAB->{editing=true;replaceName=true}
 LEFT,RIGHT->draft=draft.copy(icon=(draft.icon+if(k==LEFT)3 else 1)%4)
 in F1..F3->selected=Level.entries[k-F1]
 H->{help=true;page=0}
 L->{viewing=selected;board=true}
 }
 return
 }
 if(help&&page==4){if(k in listOf(G,ESCAPE,H,ENTER)){help=false;page=0};return}
 if(!help&&k==G&&(mapOpen||s.stage>0)){help=true;page=4;return}
 if(mapOpen&&!help){
 when(k){
 LEFT,RIGHT,UP,DOWN->selectedVault=(selectedVault+when(k){LEFT->-1;RIGHT->1;UP->-6;else->6}).coerceIn(1,min(30,cleared+1))
 ENTER->launchVault(selectedVault)
 ESCAPE,B->{mapOpen=false;if(s.stage==0)openLobby(false)}
 H->{page=0;help=true}
 }
 return
 }
 if(k==F4&&!help){openLobby(true);return}
        if (k == C) {
            if(lobby)setupRing=!setupRing else selectMode(!ringMode); return
        }
        if (help) {
            when (k) {
                LEFT -> page = (page + 3) % 4
                RIGHT, TAB -> page = (page + 1) % 4
                H, ENTER, ESCAPE -> help = false
                in NUM_1..NUM_4 -> page = k - NUM_1
            }
            return
        }
        if (k == V && !viewer && host == null) {
            viewer = true
            (Gdx.app as Lwjgl3Application).newWindow(
                GameWindow(null, this),
                Lwjgl3WindowConfiguration().apply { setTitle("Nocturne | Spectator"); setWindowedMode(960, 607) })
            return
        }
        when (k) {
            F11 -> {
                if (Gdx.graphics.isFullscreen) Gdx.graphics.setWindowedMode(
                    1080,
                    683
                ) else Gdx.graphics.setFullscreenMode(Gdx.graphics.displayMode); return
            }

            H -> {
                page = 0; help = !help; board = false; return
            }

            L -> {
                viewing=level;board = !board; help = false; return
            }

            M -> {
                sound = !sound && effect != null; return
            }
        }
        if (help || board) {
            help = false; board = false; return
        }
        when (k) {
            B->if(mode=="Ready"||mode=="Campaign")showMap()
 NUM_5,NUM_6->if(mode=="Campaign"&&!paused)campaignPower(s,k-NUM_5)
 in F1..F3 -> if(mode=="Ready")choose(Level.entries[k-F1])
 ENTER, ESCAPE -> if(mode=="Campaign"&&s.end!=""){if(s.end=="Heist complete")showMap() else launchVault(s.stage)}else if(mode=="Ready"||s.end!=""){
 if(mode=="Heist"&&s.end=="Heist complete")choose(Level.entries[(level.ordinal+1)%3])
 start("Heist",if(mode=="Ready")s.seed else newSeed())
 }else paused=!paused

            N -> start("Ready", newSeed())
            P -> if(s.stage==0)start("Practice", s.seed)
            D -> if(s.stage==0)start("Demo", 1.0)
            R -> if(s.stage>0)launchVault(s.stage) else if (tape.isNotEmpty()){ choose(savedLevel);start("Replay", savedSeed)} else note(s, "Play a move first to record a replay")
            UP -> input(if (ringMode) 10 else 0)
            DOWN -> input(if (ringMode) 12 else 2)
            LEFT -> input(if (ringMode) 13 else 3)
            RIGHT -> input(if (ringMode) 11 else 1)
            Z -> input(10)
            X -> input(12)
            SPACE -> input(4)
            S -> input(9)
            in NUM_1..NUM_4 -> input(k - NUM_1 + 5)
        }
    }

    val pad = GLFWGamepadState.create()
    val buttons = intArrayOf(NUM_1, NUM_2, SPACE, NUM_3, NUM_4, H, M, ENTER, 0, 0, 0, UP, RIGHT, DOWN, LEFT)
    val held = BooleanArray(buttons.size)
    fun controller() {
        if (glfwGetGamepadState(GLFW_JOYSTICK_1, pad)) for (i in buttons.indices) {
            val down = pad.buttons(i).toInt() != 0; if (down && !held[i]) key(buttons[i]); held[i] = down
        }
    }

    override fun resize(width: Int, height: Int) {
        vp.update(width, height, true)
    }

    override fun render() {
if(smoke!=null&&match!=null&&match!!.seconds==0.0&&!lobby){
            val m=match!!
            fun press(x:Int,y:Int){
                val sx=vp.screenX+(x*vp.screenWidth/1440.0).roundToInt()
                val sy=Gdx.graphics.height-vp.screenY-vp.screenHeight+(y*vp.screenHeight/910.0).roundToInt()
                check(Gdx.input.inputProcessor.touchDown(sx,sy,0,0))
            }
            openLobby(true)
            press(920,275);check(editing)
            press(1100,410);check(draft.icon==2&&!editing)
            press(1220,582);check(selected==Level.EXPERT)
            press(1220,676);check(!setupRing)
            press(450,742);check(format==Format.TEAM)
            press(1080,785);check(second)
            key(ESCAPE);key(ESCAPE);check(!lobby)
            val (x,y)=pos(80)
            press((10+x*700/960).roundToInt(),(140+y*660/910).roundToInt())
            check(m.boards[0].goal==80)
            m.key(D)
            m.seconds=.001
        }

        if (host == null) {
            controller()
            if(filming){
                if(frameNo==45){key(B);check(boothMode);key(V)}
                if(event.active&&frameNo%5==0){
                    val v=event.vault
                    if(v.goal==null){
                        val x=v.cores.minByOrNull{v.map.dist[v.p.x][it]}?:80
                        val (a,b)=pos(x)
                        event.click((480+a).roundToInt(),b.roundToInt())
                    }
                    if(v.t>2 && v.bots.any{v.map.dist[it.x][v.p.x]<=3} && v.cd[0]<=v.t)key(NUM_1)
                    if(v.t>4&&v.cd[2]==0.0&&event.prisms>=2)key(NUM_3)
                }
            }
            if(boothMode){
                event.frame(if(filming)1.0/15 else Gdx.graphics.deltaTime.toDouble())
                dial.boothView(event)
            }else{
            if(!mapOpen && match==null && !lobby && !paused && !help && !board && mode != "Ready" && s.end == "") {
                elapsed += (if (smoke != null) .25f else min(.15f, Gdx.graphics.deltaTime))*level.speed
                while (elapsed >= .025f && s.end == "") {
                    val score = s.score;
                    val hp = s.hp
                    if (mode == "Demo") pilot(s)
                    if (mode == "Replay") tape[tick]?.forEach { command(it) }
                    step(s); tick++; elapsed -= .025f
                    if (sound && (score != s.score || hp != s.hp)) effect?.play(
                        .45f,
                        if (hp != s.hp) .5f else 1f,
                        ((pos(s.p.x)[0] - 480) / 405).toFloat()
                    )
                    if(s.end=="Heist complete"&&mode=="Campaign")saveEscape()
                    if (s.end == "Heist complete" && mode == "Heist") {
                        val updated=(rows(level)+Record(player,s.score,s.t)).ranked()
 records[level]=updated
 scores=updated.map{it.points}
                        runCatching { prefs.putString(level.scoreKey, updated.encode()).flush() }.onFailure {
                            note(
                                s,
                                "Score saved for this session only"
                            )
                        }
                    }
                }
            }
            if(help&&page==4)dial.defenseGuide() else if (help) dial.guide(page, if(lobby)setupRing else ringMode) else if(briefing!=null)dial.brief(briefing!!,format,second,setupRing) else if(board)dial.ranking(player,viewing,rows(viewing)) else if(lobby)dial.welcome(draft,selected,editing,setupRing,switching,format,second) else if(mapOpen)dial.campaignMap(selectedVault,cleared,player,level,localOnly) else if(match!=null){match!!.frame(Gdx.graphics.deltaTime);match!!.draw(dial)} else dial.draw(
                s,
                if (board) "Scores" else if (paused) "Paused" else mode,
                ringMode,
                scores,
                sound,level,elapsed,player
            )
        }
            }
        if(host?.boothMode==true){if(host.event.active)dial.liveBoard(host.event,host.dial) else dial.boothView(host.event,true);host.audienceSeen=true}
        val surface=if(host!=null&&!host.boothMode)host.dial else dial
        pixels.clear(); pixels.put((surface.image.raster.dataBuffer as DataBufferInt).data); pixels.flip()
        tex.bind(); Gdx.gl.glTexSubImage2D(
            GL20.GL_TEXTURE_2D,
            0,
            0,
            0,
            1440,
            910,
            GL20.GL_RGBA,
            GL20.GL_UNSIGNED_BYTE,
            pixels
        )
        ScreenUtils.clear(0f, 0f, 0f, 1f); vp.apply(); batch.projectionMatrix =
            vp.camera.combined; batch.begin(); batch.draw(tex, 0f, 0f, 1440f, 910f, 0f, 1f, 1f, 0f); batch.end()
        if(filming){
            val folder=smoke!!.parentFile
            val frame=Pixmap.createFromFrameBuffer(0,0,Gdx.graphics.width,Gdx.graphics.height)
            PixmapIO.writePNG(Gdx.files.absolute(File(folder,"shot%04d.png".format(frameNo)).path),frame,1,true)
            frame.dispose()
            frameNo++
            if(frameNo>60&&!event.active&&!event.result){
                check(audienceSeen&&event.rows.isNotEmpty())
                smoke.writeText("Live standings and reset verified. Frames: $frameNo")
                Gdx.app.exit()
            }
        }
        if(host?.filming==true && host.event.active && host.frameNo==165){val f=Pixmap.createFromFrameBuffer(0,0,Gdx.graphics.width,Gdx.graphics.height);PixmapIO.writePNG(Gdx.files.absolute(File(host.smoke!!.parentFile,"live.png").path),f,1,true);f.dispose()}
        if(host?.filming==true && host.event.result && !File(host.smoke!!.parentFile,"standings.png").exists()){
            val frame=Pixmap.createFromFrameBuffer(0,0,Gdx.graphics.width,Gdx.graphics.height)
            PixmapIO.writePNG(Gdx.files.absolute(File(host.smoke!!.parentFile,"standings.png").path),frame,1,true)
            frame.dispose()
        }
        if(smoke!=null && match!=null && match!!.seconds>=.4){
 val m=match!!
 check(m.boards[0].p.x!=m.boards[1].p.x)
 val frame=Pixmap.createFromFrameBuffer(0,0,Gdx.graphics.width,Gdx.graphics.height)
 PixmapIO.writePNG(Gdx.files.absolute(smoke.absolutePath+".race.png"),frame,-1,true)
 frame.dispose();m.arena.g.dispose();match=null;start("Demo",1.0)
 }
 if (smoke != null && tick in 10..19) {
            val pic = Pixmap.createFromFrameBuffer(
                0,
                0,
                Gdx.graphics.width,
                Gdx.graphics.height
            ); PixmapIO.writePNG(Gdx.files.absolute(smoke.absolutePath + ".png"), pic, -1, true); pic.dispose(); key(V)
        }
        if (smoke != null && s.end != "") {
            smoke.writeText("${s.end} ${s.t} ${Gdx.gl.glGetString(GL20.GL_RENDERER)}"); Gdx.app.exit()
        }
    }

    override fun dispose() {
 match?.arena?.g?.dispose()
        host?.viewer = false; effect?.dispose(); batch.dispose(); shader.dispose(); tex.dispose(); dial.g.dispose()
    }
}






