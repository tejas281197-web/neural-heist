import java.awt.Color
import kotlin.math.*
import kotlin.random.Random
import java.io.File
import javax.imageio.ImageIO

val chapters=listOf("Brass Meridian","Glass Reef","Ember Forge","Violet Circuit","Midnight Crown")
val hues=listOf(Color(253,200,102),Color(90,228,233),Color(255,134,78),Color(188,151,255),Color(255,104,161))
val vaultNames=listOf(
 "First Light","Twin Keys","Sun Dial","Inner Orbit","Clockwork","The Watchman",
 "Undertow","Sea Glass","Drift Lines","Cold Current","Tidal Lock","The Diver",
 "Cinders","Kiln","Sparks","Bellows","Firewalk","The Smith",
 "Cross Talk","Phase Shift","Stray Signal","Relay","Feedback","The Oracle",
 "Moonrise","Black Ice","Eclipse","Last Beacon","Nightfall","The Sovereign")
fun chapter(n:Int)=(n-1)/6
fun boss(n:Int)=n>0 && n%6==0
fun cadence(n:Int)=if(n==0)7.0 else 8.0-(n-1)*.14
fun stage(n:Int):Vault{
 require(n in 1..30)
 val rng=Random(7109*n)
 val s=fresh((1021+n*7919).toDouble())
 s.stage=n
 s.shift=cadence(n)
 val c=chapter(n)
 s.bridges=Array(5){r->
    val count=when(c){0->5;1->4;2->if(r%2==0)3 else 5;3->3;else->if(r==2)2 else 3}
    val origin=rng.nextInt(16)
    Array(count){j->(origin+j*16/count+rng.nextInt(2))%16}
 }
 s.map=layout(s)
 s.cores=Array(3){i->(i*2+rng.nextInt(2))*16+rng.nextInt(16)}
 for(i in 0..2)while(s.cores[i] in listOf(72,80,28,51,93,16))s.cores[i]=turn(s.cores[i],1)
 s.dots=s.dots.filter{it !in s.cores}.toTypedArray()
 s.mines=(0..95).filter{it !in s.cores && it !in s.dots && it !in listOf(72,80,71,73)}.shuffled(rng).take(if(n<3)0 else 1+n/3).toMutableSet()
 if(boss(n)){
    s.bots+=actor(16)
    s.routes=Array(4){emptyArray()}
 }
 return s
}

fun campaignPower(s:Vault,k:Int){
 if(s.stage==0||s.end!=""||k !in 0..1)return
 if(s.stage<if(k==0)4 else 10)return
 if(s.energy<25||s.t<s.special[k])return
 s.energy-=25;s.special[k]=s.t+10
 if(k==0){
    s.suppress(4)
    s.bots.filter{s.map.dist[s.p.x][it.x]<=4}.forEach{it.stun=max(it.stun,s.t+2.5)}
    note(s,"Pulse stunned nearby hunters")
 }else{
    s.wardUntil=s.t+4
    s.shield=max(s.shield,s.wardUntil)
    note(s,"Ward blocks hits and mines")
 }
}

fun Dial.campaignMap(selected:Int,cleared:Int,p:Pilot,level:Level,localOnly:Boolean){
 g.color=ink;g.fillRect(0,0,1440,910)
 text("N O C T U R N E     /     SOLO CAMPAIGN",68,64,18,gold)
 text("The thirty vaults",65,135,54,pale,false,true)
 text("${p.name}    /    ${level.label}    /    $cleared of 30 cleared",68,184,22,mint)
 text("Esc    Back",1250,77,21,muted)
 val last=(cleared+1).coerceAtMost(30)
 for(c in 0..4){
    val y=236+c*108
    text("0${c+1}",69,y+28,18,hues[c])
    text(chapters[c],69,y+61,23,pale)
    for(i in 0..5){
        val n=6*c+i+1;val x=296+i*97
        tile(x,y,84,82,n==selected)
        val col=if(n>last)Color(106,127,149) else hues[c]
        text("%02d".format(n),x+42,y+37,26,col,true)
        text(when{n<=cleared->"CLEAR";boss(n)->"BOSS";n>last->"LOCK";else->"OPEN"},x+42,y+63,14,col,true)
    }
 }
 val c=chapter(selected)
 tile(910,236,462,515)
 text(if(boss(selected))"BOSS   /   $selected" else "VAULT   /   $selected",945,286,19,hues[c])
 text(vaultNames[selected-1],945,341,34,pale,false,true)
 text(if(boss(selected))"Two waves of 3 prisms. Exit at top." else "Collect 3 prisms. Exit at the top.",945,388,21)
 text(if(boss(selected))"The violet boss intercepts your route." else listOf("Learn the bridge patterns.","Hunters now predict turns.","Alternating dense and sparse links.","Hunters cut off the next prism.","Two bridges guard the middle ring.")[c],945,424,19,muted)
 text(if(selected>=3)"Red X mines drain 20 energy each." else "Green sparks restore 14 energy.",945,459,19,muted)
 text("Prism keys    "+codes(selected).joinToString("   /   "){it.toList().joinToString("+")},945,493,19,gold)
 text(if(selected>=4)"5    Pulse   /   Stun within 4 steps" else "Pulse unlocks at vault 4",945,549,19,mint)
 text(if(selected>=10)"6    Ward   /   Block hits for 4s" else "Ward unlocks at vault 10",945,584,19,mint)
 text("G    Learn how to disable defenses",945,616,19,gold)
 g.color=hues[c];g.fillRoundRect(943,649,396,69,18,18)
 text(if(selected<=cleared)"ENTER    Replay vault" else "ENTER    Start vault",1141,692,24,ink,true)
 text("Arrows select a vault    /    B returns to this map during play",68,820,20,pale)
 text(if(localOnly)"Progress is available this session only." else "Progress saves after each escape under your nickname.",68,859,19,muted)
}
fun checkCampaign(){
 checkDefenses()
 val layouts=mutableSetOf<String>()
 for(n in 1..30){
    val s=stage(n)
    check(s.map.dist.all{row->row.all{it<96}})
    check(layouts.add(s.bridges.contentDeepToString()))
    check(s.bots.size==if(boss(n))4 else 3)
    while(s.end==""){
        tacticalPilot(s)
        step(s)
    }
    check(s.end=="Heist complete"&&(!boss(n)||s.phase==2)){"Vault $n failed: ${s.end}"}
 }
 val d=Dial()
 d.defenseGuide()
 ImageIO.write(d.image,"png",File("build/defenses.png"))
 d.campaignMap(18,17,Pilot("Nova"),Level.NORMAL,false)
 ImageIO.write(d.image,"png",File("build/campaign.png"))
 d.draw(stage(24),"Campaign",true,emptyList(),true)
 ImageIO.write(d.image,"png",File("build/boss.png"))
 val v=stage(10);v.bots[0]=actor(v.p.x)
 campaignPower(v,0);check(v.bots[0].stun>0)
 campaignPower(v,1);check(v.shield==4.0 && v.energy==30)
 val trap=stage(12);trap.shield=0.0;trap.p=actor(trap.mines.first());advancePlayer(trap)
 check(trap.energy==60)
 val ui=GameWindow(null)
 ui.openLobby(false);ui.changeFormat(Format.CAMPAIGN);ui.key(com.badlogic.gdx.Input.Keys.ENTER)
 check(ui.mapOpen && ui.match==null)
 ui.launchVault(2);check(ui.mapOpen)
 ui.launchVault(1);ui.saveEscape();ui.showMap();check(ui.selectedVault==2)
 ui.player=Pilot("Other");ui.showMap();check(ui.selectedVault==1)
 println("30 distinct campaign wins, five two-phase bosses, powers, traps, unlocks and profile isolation passed")
}
