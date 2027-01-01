import java.awt.Color
import java.time.LocalDate
import com.badlogic.gdx.Input.Keys.*
import kotlin.math.*
import java.io.File
import javax.imageio.ImageIO

class Booth(val save:(Booth)->Unit={},val today:()->LocalDate={LocalDate.now()}){
 var stats=Insights()
 val trial=Trial(File(System.getProperty("user.home"),"Nocturne/Trial.csv"))
 var day=today()
 var rows=listOf<Record>()
 var count=0
 var stored=true
 var active=false
 var result=false
 var reset=0.0
 var seconds=0.0
 var fraction=0.0
 var guest=Pilot()
 var vault=fresh()
 var cleared=0
 var bank=0
 var hits=0
 var echoes=0
 var fooled=0
 var casts=0
 var prisms=0
 var inputAt=-1.0
 var rank=0
 var action="Click a gold prism to move"
 var activity=0.0
 val score get()=bank+vault.score
 fun roll(){
    if(!active&&!result&&day!=today()){
        day=today();rows=emptyList();count=0
    }
 }
 fun next(){
    vault=fresh((day.toEpochDay()*104729L+cleared*7919L).toDouble())
    vault.booth=true
    fraction=0.0
 }
 fun begin(){
    trial.record(this,true);resetRound();roll();trial.start()
    count++
    guest=Pilot("Pilot "+count.toString().padStart(3,'0'),count%4)
    active=true;next();save(this)
 }
 fun resetRound(){
    stats=Insights();active=false;result=false;reset=0.0;seconds=0.0;fraction=0.0;guest=Pilot()
    cleared=0;bank=0;hits=0;echoes=0;fooled=0;casts=0;prisms=0;rank=0
    inputAt=-1.0;activity=0.0;action="Click a gold prism to move";vault=fresh()
 }
 fun finish(){
    if(!active)return
    active=false;result=true;reset=if(trial.enabled)20.0 else 9.0
    if(inputAt>=0 && score>0){
        val entry=Record(guest,score,seconds)
        rows=(rows+entry).ranked()
        rank=rows.indexOf(entry)+1
        save(this)
    }
 }
 fun touched(){stats.respond(this);if(inputAt<0)inputAt=seconds;activity=seconds}
 fun route(x:Int){
    if(!active||x !in 0..95)return
    touched();vault.goal=x;vault.queue=-1;vault.drive=-1
    action=if(x==80)"Heading to the gate" else "Following the mint path"
 }
 fun unlocked(i:Int)=i==0||prisms>=i
 fun key(k:Int){
    if(result&&trial.enabled&&k in NUM_1..NUM_5){trial.rating=k-NUM_1+1;return}
    if(!active){if(k==ENTER||k==SPACE)begin();return}
    when(k){
        UP,RIGHT,DOWN,LEFT->{touched();steer(vault,listOf(UP,RIGHT,DOWN,LEFT).indexOf(k))}
        SPACE->{touched();reverseShip(vault)}
        in NUM_1..NUM_4->{
            touched()
            val i=k-NUM_1
            if(unlocked(i))stats.attempts++
            if(unlocked(i)&&power(vault,i)){
                casts++;if(i==0)echoes++
                action=namesOfPowers[i]+" activated"
            }else action=if(!unlocked(i))"Collect $i prism(s) to unlock" else "Check energy and cooldown"
        }
    }
 }
 fun click(x:Int,y:Int){
    if(result&&trial.enabled&&y in 660..709&&x in 795..1144){trial.rating=1+(x-795)/70;return}
    if(!active){if(y in 705..816 && x in 405..1035)begin();return}
    if(x in 40..425 && y in 410..546){
        key(NUM_1+(if(x>=233)1 else 0)+(if(y>=480)2 else 0));return
    }
    if(x<480)return
    fun dist(i:Int):Double{val(a,b)=pos(i);return hypot(a+480-x,b-y)}
    val target=(vault.cores.toList()+80).firstOrNull{dist(it)<31}?: (0..95).minBy{dist(it)}
    if(dist(target)<38)route(target)
 }
 fun frame(dt:Double){
    if(result){reset-=dt;if(reset<=0){trial.record(this,false);resetRound()};return}
    if(!active){roll();return}
    val delta=min(dt,60.0-seconds)
    seconds+=delta
    fraction+=delta*.70
    while(fraction+1e-9>=.025 && active){
        val v=vault
        val hp=v.hp;val cores=v.cores.size;val decoys=v.fooled
        val prev=v.p.x;step(v);stats.observe(this,v,prev,hp);fraction-=.025
        if(v.hp<hp){hits++;action="Hit! Choose a new route"}
        if(v.fooled>decoys){fooled++;action="Hunter fooled   +150"}
        if(cores>v.cores.size){
            if(prisms==0)stats.firstPrism=seconds;prisms++;action=if(v.cores.isEmpty())"Gate open! Click EXIT at the top" else "Prism secured   +500"
        }
        if(v.end=="Heist complete"){
            bank+=v.score;cleared++;next();action="Escaped! Race the next vault"
        }else if(v.end!="")finish()
    }
    if(active&&seconds>=60.0-1e-8)finish()
    if(active&&seconds-activity>20.0)finish()
 }
}
fun Dial.boothView(b:Booth,audience:Boolean=false){
 if(!b.active||audience){
    g.color=ink;g.fillRect(0,0,1440,910)
    text("N O C T U R N E      /      BOOTH CHALLENGE",720,68,20,gold,true)
    val title=when{audience->"Daily leaderboard";b.result->if(b.rank>0)"Rank #"+b.rank+"   /   "+b.guest.name else b.guest.name+"   /   Time up";else->"Beat the hunters"}
    text(title,720,153,57,pale,true,true)
    if(audience){
        text("${b.day}     /     Top five on this computer",720,207,22,muted,true)
        repeat(5){i->
            val entry=b.rows.getOrNull(i);val y=246+i*91
            tile(202,y,1036,76,entry!=null&&entry.player==b.guest)
            text("0${i+1}",268,y+49,27,if(i==0)gold else muted,true)
            if(entry!=null)badge(360,y+38,entry.player.icon)
            text(entry?.player?.name?:"Open spot",410,y+49,25,pale)
            text(entry?.points?.let{"%,d pts".format(it)}?:"—",1095,y+49,26,mint,true)
        }
        text(if(b.active)"LIVE     ${b.guest.name}      /      ${b.score} pts      /      ${ceil(60-b.seconds).toInt()}s left" else "Next challenger   /   Press Enter on the player screen",720,778,26,gold,true)
        text(if(b.stored)"Offline standings    ·    Reset at local midnight" else "Session only   /   Storage unavailable",720,846,19,muted,true)
        return
    }
    if(b.result){
        report(b)
        if(b.trial.enabled){
            text("Enjoyment   1 low to 5 high",565,699,19,pale,true)
            for(i in 1..5)text(i.toString(),760+i*70,699,23,if(i==b.trial.rating)mint else muted,true)
        }
    }else{
        text("One minute. Three prisms. How many vaults can you escape?",720,219,26,mint,true)
        listOf("Click gold prisms","Dodge red eyes","Escape at the top").forEachIndexed{i,t->
            val x=92+i*426;tile(x,284,404,290)
            when(i){0->jewel(x+202,369,gold,28);1->{dot(x+202,369,35,red);dot(x+202,369,19,ink)};else->jewel(x+202,369,mint,28)}
            text(t,x+202,466,26,pale,true)
            text(listOf("Your ship follows the path.","Click Echo to distract them.","Collect three, then click EXIT.")[i],x+202,516,21,muted,true)
        }
        text("Today’s best     /     ${b.rows.firstOrNull()?.points?:0} points",720,656,25,gold,true)
    }
    g.color=gold;g.fillRoundRect(406,711,628,88,23,23)
    text(if(b.result)"ENTER    Play again    /    ${ceil(b.reset).toInt()}s" else "ENTER     Start 60-second run",720,765,30,ink,true)
    text(if(b.trial.failed)"CSV unavailable" else "V    Second screen            Esc    Main menu",720,864,20,muted,true)
    return
 }
 val s=b.vault
 draw(s,"Booth",false,emptyList(),false,partial=b.fraction.toFloat())
 g.color=ink;g.fillRect(0,0,465,910)
 dot(960,455,91,ink)
 text("SECONDS",960,418,15,gold,true)
 text(ceil(60-b.seconds).toInt().toString(),960,480,58,pale,true,true)
 text("${3-s.cores.size} / 3",960,514,21,mint,true)
 text("N O C T U R N E    /    LIVE",39,64,17,gold)
 text(b.guest.name,38,125,43,pale,false,true)
 text("%,d pts".format(b.score),40,184,39,mint)
 text("${s.hp} shields     /     ${s.energy} energy     /     Vault ${b.cleared+1}",40,229,20,pale)
 tile(37,261,389,116,true)
 text(if(s.cores.isEmpty())"Click EXIT at the top" else "Click a gold prism",55,306,25,mint)
 text(b.action,55,347,19,pale)
 for(i in 0..3){
    val x=40+i%2*197;val y=410+i/2*70
    tile(x,y,184,60,b.unlocked(i)&&s.cd[i]<=s.t)
    val status=when{!b.unlocked(i)->"$i prism"+if(i==1)"" else "s";s.cd[i]>s.t->"${ceil((s.cd[i]-s.t)/.70).toInt()}s";else->namesOfPowers[i]}
    text(if(!b.unlocked(i))"After "+status else "${i+1}   "+status,x+92,y+38,19,if(b.unlocked(i))pale else muted,true)
 }
 text("Hunter prediction",40,608,27,pale,false,true)
 val pred=predict(s)
 text(listOf("Inward","Clockwise","Outward","Counterclockwise")[pred.choice]+"    /    ${pred.confidence}% weight",40,649,21,gold)
 g.color=Color(40,60,77);g.fillRect(40,671,375,7);g.color=gold;g.fillRect(40,671,375*pred.confidence/100,7)
 text(if(b.stats.warned)"DANGER   ·   Reroute or use Echo" else "Decoys caught    ${b.fooled} / ${b.echoes}",40,727,20,if(b.stats.warned)red else mint)
 text(when{b.stats.warned->"A hunter is within two steps";s.ghost!=null->"Echo draws hunters off course";s.dark>s.t->"Hunters track your last position";else->"Click a node to change route."},40,795,19,pale)
 text("1  Echo     2  Hide     3  Scan     4  Shift",40,833,19,muted)
 text("V   Live standings     /     Esc   End run",40,874,18,muted)
}
fun checkBooth(){
 var date=LocalDate.of(2027,1,1)
 val b=Booth(today={date})
 repeat(100){
    b.begin();check(b.seconds==0.0&&b.score==0&&b.vault.hp==3)
    b.key(NUM_4);check(b.casts==0)
    repeat(2401){
        if(b.active){
            val v=b.vault
            if(v.goal==null)b.route(v.cores.minByOrNull{v.map.dist[v.p.x][it]}?:80)
            b.frame(.025)
        }
    }
    check(b.result&&b.cleared>0&&b.seconds<=60.0001)
    b.frame(10.0);check(!b.active&&!b.result)
 }
 check(b.rows.size==5&&loadRecords(b.rows.encode())==b.rows)
 val d=Dial()
 val test=Booth()
 test.trial.enabled=true
 test.trial.pending=false
 test.stats.warned=true;test.stats.warning=0.0;test.seconds=.5;test.stats.respond(test)
 check(test.stats.scores(test)[0]==75&&test.stats.scores(test)[3]==null)
 d.boothView(b,true)
 ImageIO.write(d.image,"png",File("build/spectator.png"))
 date=date.plusDays(1);b.frame(.016);check(b.rows.isEmpty())
 b.begin();b.frame(21.0);check(b.result)
 b.begin();b.click(960,83);check(b.vault.goal==80)
 d.boothView(b);ImageIO.write(d.image,"png",File("build/booth.png"))
 println("100 booth cycles, ability gating, offline standings, idle reset and date rollover passed")
}

