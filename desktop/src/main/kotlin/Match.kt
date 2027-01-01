import com.badlogic.gdx.Input.Keys.*
import java.awt.*
import kotlin.math.*

enum class Format(val title:String,val rule:String){
 SOLO("Solo","Escape with three prisms in 90 seconds."),
 RACE("PvP Race","Escape first or be the last pilot alive. A timeout is a draw."),
 TEAM("Co-op","Share three prisms. Both pilots must escape. Either loss ends the run."),
 SPRINT("Sprint","Highest score in 30 game seconds wins. Escape early to bank a bonus."),
 CAMPAIGN("Campaign","Escape 30 vaults. Defeat a boss every sixth vault by escaping.")
}
class Match(val kind:Format,val names:List<Pilot>,val level:Level,val seed:Double,val rings:BooleanArray=booleanArrayOf(true,true)){
 val boards=List(2){fresh(seed)}
 val controls=listOf(listOf(A,D,W,S,Q,com.badlogic.gdx.Input.Keys.E,NUM_1,NUM_2,NUM_3,NUM_4),
 listOf(LEFT,RIGHT,UP,DOWN,SLASH,PERIOD,NUM_7,NUM_8,NUM_9,NUM_0))
 var ready=true
 var pause=false
 var result=""
 var seconds=0.0
 var remaining=0f
 
 val arena=Dial()
 fun click(x:Int,y:Int){
 if(ready||pause||result!="")return
 val i=(x/720).coerceIn(0,1)
 val u=x-i*720
 val b=boards[i]
 if(b.end!="")return
 if(y in 797..845 && u in 30..684){power(b,(u-30)/166);return}
 if(y>=850){key(if(i==0)F1 else F2);return}
 if(y !in 140..796)return
 val a=(u-10)*960.0/700
 val c=(y-140)*910.0/660
 fun distance(n:Int):Double{val (h,v)=pos(n);return hypot(h-a,v-c)}
 val target=(0..95).minBy{distance(it)}
 if(distance(target)<=35){b.goal=target;b.drive=-1;b.queue=-1}
 }
 fun key(k:Int){
 if(k==F1||k==F2){
 val i=if(k==F1)0 else 1
 rings[i]=!rings[i]
 boards[i].apply{drive=-1;queue=-1;goal=null}
 return
 }
 if(k==ENTER||k==ESCAPE){
 if(ready){ready=false}else pause=!pause
 return
 }
 if(ready||pause||result!="")return
 for((i,b) in boards.withIndex()){
 if(b.end!="")continue
 if(i==1 && (k==Z||k==X)){orbit(b,if(k==Z)0 else 2);continue}
 when(val n=controls[i].indexOf(k)){
 in 0..3->{val d=intArrayOf(3,1,0,2)[n];if(rings[i])orbit(b,d)else steer(b,d)}
 4->reverseShip(b)
 5->{b.drive=-1;b.queue=-1;b.goal=null}
 in 6..9->power(b,n-6)
 }
 }
 }
 fun finish(winner:Int)=if(winner<0)"Draw" else "P${winner+1} wins  /  "+names[winner].name
 fun update(){
 if(ready||pause||result!="")return
 val a=boards[0];val b=boards[1]
 seconds=round((seconds+.025)*1000)/1000
 step(a);step(b)
 val win="Heist complete"
 when(kind){
 Format.TEAM->{
 if(!a.cores.contentEquals(b.cores)){
 val left=a.cores.filter{it in b.cores}.toTypedArray()
 a.cores=left;b.cores=left.copyOf()
 }
 if(boards.any{it.end!=""&&it.end!=win})result="Team intercepted"
 else if(boards.all{it.end==win})result="Both pilots escaped"
 }
 Format.RACE->{
 result=when{
 a.end==win&&b.end==win->finish(-1)
 a.end==win->finish(0)
 b.end==win->finish(1)
 a.end!=""&&b.end!=""->finish(-1)
 a.end!=""->finish(1)
 b.end!=""->finish(0)
 else->""
 }
 }
 Format.SPRINT->if(seconds>=30||boards.all{it.end!=""})result=finish(when{a.score>b.score->0;b.score>a.score->1;else->-1})
 else->error("Unexpected solo match")
 }
 }
 fun frame(dt:Float){
 if(ready||pause||result!="")return
 remaining+=min(.15f,dt)*level.speed
 while(remaining>=.025f&&result==""){update();remaining-=.025f}
 }
 fun draw(out:Dial)=with(out){
 g.color=ink;g.fillRect(0,0,1440,910)
 val left=ceil((if(kind==Format.SPRINT)30 else 90)-seconds).toInt()
 text(kind.title+"    /    "+level.label,38,45,25,gold)
 text("$left s",720,47,32,pale,true)
 text("Enter   Pause      F4   Change mode",1060,43,19,muted)
 for(i in 0..1){
 val b=boards[i];val x=i*720
 val p=names[i];val tint=if(i==0)mint else gold
 tile(x+22,69,676,66)
 badge(x+60,102,p.icon,22)
 text("P${i+1}   "+cleanName(p.name,185),x+98,111,23,tint)
 text("${b.hp} shields     ${b.energy} energy     ${b.score} pts",x+383,110,20,pale)
 arena.draw(b,"Local",rings[i],emptyList(),false,level,remaining,p)
 g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR)
 g.drawImage(arena.image,x+10,140,x+710,800,480,0,1440,910,null)
 if(kind==Format.SPRINT && b.end==""){
 dot(x+360,470,60,ink);text("$left",x+360,479,39,gold,true);text("${3-b.cores.size} / 3",x+360,506,16,mint,true)
 }
 if(b.end!=""&&result==""){
 tile(x+147,420,426,100);text(if(b.end=="Heist complete")"Escaped" else b.end,x+360,480,26,tint,true)
 }
 val keys=if(i==0)listOf("1","2","3","4")else listOf("7","8","9","0")
 for(j in 0..3){
 val xx=x+30+166*j
 val label=if(b.cd[j]>b.t)"${ceil(b.cd[j]-b.t).toInt()}s" else listOf("Echo","Veil","Scan","Shift")[j]
 tile(xx,797,156,47)
 text(keys[j]+"    "+label,xx+78,828,19,if(b.cd[j]>b.t)muted else tint,true)
 }
 val scheme=if(rings[i])"Ring" else "Screen"
 text("F${i+1}   $scheme      "+if(i==0)"WASD move     Q reverse     E stop" else "Arrows move    Z/X in/out    / reverse    . stop",x+360,883,20,pale,true)
 }
 if(ready||pause||result!=""){
 g.color=Color(3,8,18,170);g.fillRect(0,0,1440,910)
 tile(201,190,1038,525)
 text("N O C T U R N E     /     LOCAL MULTIPLAYER",720,248,18,gold,true)
 text(if(result!="")result else if(pause)"Paused" else kind.title,720,324,46,pale,true,true)
 text(kind.rule,720,377,23,mint,true)
 if(result==""){
 text("P1    W A S D   move     Q reverse     E stop     1–4 powers",720,444,22,pale,true)
 text("P2    Arrow keys   move     / reverse     . stop     7 8 9 0 powers",720,490,22,pale,true)
 text("F1 / F2 switch each pilot’s controls. Click a node on either board to move.",720,544,20,muted,true)
 }else{
 for(i in 0..1)text("P${i+1}     ${names[i].name}      /      ${boards[i].score} points",720,449+i*53,25,pale,true)
 }
 g.color=gold;g.fillRoundRect(473,582,494,61,14,14)
 text("ENTER     "+(if(result!="")"Rematch" else if(pause)"Resume" else "Start together"),720,622,24,ink,true)
 text("F4    Player setup and game modes",720,683,18,muted,true)
 }
 }
}
fun checkMatches(){
 val names=listOf(Pilot("Nova"),Pilot("Orion",1))
 fun make(f:Format)=Match(f,names,Level.NORMAL,1.0).apply{key(ENTER)}
 val ui=GameWindow(null)
 ui.openLobby(false)
 ui.key(M);ui.key(ENTER);check(ui.second)
 ui.key(ENTER);check(ui.match?.kind==Format.RACE)
 ui.key(ENTER);ui.key(D);ui.key(LEFT);ui.match!!.frame(.1f)
 check(ui.match!!.boards.map{it.p.x}==listOf(73,71))
 ui.key(F4);ui.changeFormat(Format.SOLO);ui.key(ENTER);check(ui.match==null)
 val race=make(Format.RACE)
 check(race.boards[0].bridges.contentDeepEquals(race.boards[1].bridges))
 race.key(D);race.key(LEFT);race.update()
 check(race.boards[0].p.x==73&&race.boards[1].p.x==71)
 race.key(Q);race.key(SLASH);check(race.boards.all{it.p.x==72})
 race.key(ENTER);val time=race.seconds;race.update();check(time==race.seconds);race.key(ENTER)
 race.boards[0].end="Heist complete";race.update();check(race.result.startsWith("P1"))
 val tied=make(Format.RACE)
 tied.boards.forEach{it.end="Heist complete"};tied.update();check(tied.result=="Draw")
 val failed=make(Format.TEAM)
 failed.boards[1].end="Signal lost";failed.update();check(failed.result=="Team intercepted")
 val team=make(Format.TEAM)
 team.boards[0].cores=arrayOf(2);team.boards[1].cores=arrayOf(3);team.update()
 check(team.boards.all{it.cores.isEmpty()})
 team.boards[0].end="Heist complete";team.update();check(team.result=="")
 team.boards[1].end="Heist complete";team.update();check(team.result=="Both pilots escaped")
 val sprint=make(Format.SPRINT)
 sprint.boards.forEach{it.shield=100.0};sprint.boards[1].score=100
 repeat(1200){sprint.update()};check(sprint.result.startsWith("P2"))
 val preview=make(Format.RACE)
 preview.key(D);preview.key(LEFT);repeat(18){preview.update()}
 val d=Dial();preview.draw(d)
 javax.imageio.ImageIO.write(d.image,"png",java.io.File("build/race.png"))
 println("Local race, simultaneous movement, pause, co-op and timed sprint checks passed")
}

