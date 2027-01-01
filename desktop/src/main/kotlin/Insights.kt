import java.awt.*
import java.io.File
import java.time.LocalDateTime
import kotlin.math.*

class Insights {
 var warning=-1.0
 var warned=false
 var responses=mutableListOf<Double>()
 var steps=0
 var useful=0
 var threats=0
 var avoided=0
 var attempts=0
 var firstPrism=-1.0
 var decision="Find a prism and click to move"
 var visibleUntil=0.0
 fun say(label:String,b:Booth){decision=label;visibleUntil=b.seconds+2.0}
 fun respond(b:Booth){
    if(warning>=0){responses.add((b.seconds-warning).coerceIn(0.0,2.0));warning=-1.0}
 }
 fun observe(b:Booth,v:Vault,before:Int,hp:Int){
    if(before!=v.p.x && hp==v.hp){
        steps++
        val targets=v.cores.ifEmpty{arrayOf(80)}
        if(targets.minOf{v.map.dist[v.p.x][it]}<targets.minOf{v.map.dist[before][it]})useful++
    }
    val close=v.bots.any{it.stun<=v.t&&v.map.dist[it.x][v.p.x]<=2}
    if(!warned&&close&&hp==v.hp){warned=true;threats++;warning=b.seconds}
    if(warned&&(!close||hp!=v.hp||v.end!="")){
        if(hp==v.hp)avoided++
        if(warning>=0)responses.add(2.0)
        warned=false;warning=-1.0
    }
 }
 fun scores(b:Booth):List<Int?>{
    fun ratio(x:Int,n:Int)=if(n==0)null else (100.0*x/n).roundToInt().coerceIn(0,100)
    return listOf(if(responses.isEmpty())null else (100-50*responses.average()).roundToInt().coerceIn(0,100),
        ratio(avoided,threats),ratio(useful,steps),ratio(b.fooled,b.echoes),ratio(b.casts,attempts))
 }
}
val skillLabels=listOf("Reaction","Tactics","Navigation","Deception","Resources")
val tips=listOf("React to the red warning by changing route.","Keep two steps ahead of the red eyes.","Choose a nearer prism before crossing rings.","Send Echo just before a hunter reaches you.","Wait for energy and cooldowns before casting.")
fun Dial.report(b:Booth){
 val scores=b.stats.scores(b)
 val rated=scores.indices.filter{scores[it]!=null}
 val avg=if(rated.isEmpty())"—" else rated.map{scores[it]!!}.average().roundToInt().toString()
 val cx=395;val cy=429
 fun poly(values:List<Int>):Polygon{
    val p=Polygon()
    values.forEachIndexed{i,v->val a=2*PI*i/5;p.addPoint(cx+(sin(a)*v*1.4).toInt(),cy-(cos(a)*v*1.4).toInt())}
    return p
 }
 g.stroke=BasicStroke(2f)
 for(j in 1..4){g.color=Color(61,90,107);g.drawPolygon(poly(List(5){25*j}))}
 val p=poly(scores.map{it?:0})
 g.color=Color(90,239,211,60);g.fillPolygon(p);g.color=mint;g.drawPolygon(p)
 text("Run score   $avg / 100",cx,244,23,gold,true)
 for(i in 0..4){
    val a=2*PI*i/5
    text(skillLabels[i],cx+(sin(a)*208).toInt(),cy+(cos(a)*-172).toInt()+7,18,pale,true)
    val y=275+53*i
    text(skillLabels[i],725,y,20,pale)
    g.color=Color(32,54,74);g.fillRect(892,y-14,290,12)
    g.color=mint;g.fillRect(892,y-14,290*(scores[i]?:0)/100,12)
    text(scores[i]?.toString()?:"—",1242,y,21,gold,true)
 }
 text("No sample = —     /     Unrated skills excluded",980,548,17,muted,true)
 text("${b.score} pts   ·   ${b.prisms} prisms   ·   ${b.cleared} escapes   ·   ${b.hits} hits   ·   ${b.fooled}/${b.echoes} decoys caught   ·   ${b.casts} casts",720,610,22,pale,true)
 text(rated.minByOrNull{scores[it]!!}?.let{tips[it]}?:"Click a gold prism to start moving.",720,655,23,gold,true)
}
fun Dial.liveBoard(b:Booth,src:Dial){
 g.color=ink;g.fillRect(0,0,1440,910)
 text("N O C T U R N E    /    LIVE",54,66,23,gold)
 text("${b.guest.name}    ·    ${b.score} pts",54,122,34,pale)
 text("Daily top five",54,203,29,mint)
 repeat(5){i->
    val r=b.rows.getOrNull(i);val y=232+61*i
    text("0${i+1}    "+(r?.player?.name?:"Open spot"),55,y+27,21,muted)
    text(r?.points?.toString()?:"—",394,y+27,22,pale,true)
 }
 val v=b.vault
 val pred=predict(v)
 text("Oracle forecast",54,600,26,gold)
 text(listOf("Inward","Clockwise","Outward","Counterclockwise")[pred.choice]+"   ·   ${pred.confidence}% weight",54,646,22,pale)
 text("Mint   Player route",54,703,20,mint)
 text("Gold   Predicted next moves",54,745,20,gold)
 text("Red    Hunter approaches",54,787,20,red)
 text("${b.fooled} decoys caught   /   ${b.hits} hits",54,851,20,pale)
 g.drawImage(src.image,480,0,1440,910,480,0,1440,910,null)
 fun trace(nodes:List<Int>,c:Color){
    g.color=c;g.stroke=BasicStroke(3f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND,1f,floatArrayOf(5f,7f),0f)
    nodes.zipWithNext{a,z->val(x,y)=pos(a);val(u,w)=pos(z);g.drawLine(480+x.toInt(),y.toInt(),480+u.toInt(),w.toInt())}
 }
 trace(path(v,v.seen,pred.x,5).toList(),gold)
 for(i in v.bots.indices)trace(v.routes[i].take(4),red)
}

class Trial(val file:File){
 var enabled=false
 var repeat=false
 var pending=false
 var rating=0
 var failed=false
 var started=""
 fun start(){if(enabled){pending=true;rating=0;started=LocalDateTime.now().toString()}}
 fun record(b:Booth,again:Boolean){
    if(!pending)return
    pending=false
    runCatching{
        file.parentFile.mkdirs()
        if(!file.exists())file.writeText("start,repeat,firstInputSec,firstPrismSec,escaped,durationSec,voluntaryRematch,rating1to5,points,reaction,tactics,navigation,deception,resources\n")
        fun time(x:Double)=if(x<0)"" else "%.2f".format(java.util.Locale.US,x)
        file.appendText(listOf(started,repeat,time(b.inputAt),time(b.stats.firstPrism),b.cleared>0,time(b.seconds),again,if(rating==0)"" else rating,b.score).joinToString(",")+","+b.stats.scores(b).joinToString(","){it?.toString()?:""}+"\n")
    }.onFailure{failed=true}
    repeat=again
 }
}
