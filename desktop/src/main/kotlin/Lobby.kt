import java.awt.*
import kotlin.math.*

data class Pilot(val name:String="Guest",val icon:Int=0)
data class Record(val player:Pilot,val points:Int,val time:Double)
fun validChar(c:Char)=c.isLetterOrDigit()||c in " _-"
fun loadRecords(raw:String)=raw.split(",").mapNotNull{line->
 val f=line.split("|")
 val points=f[0].toIntOrNull()?:return@mapNotNull null
 if(f.size==1)Record(Pilot("Legacy",3),points,0.0)
 else if(f.size==4)Record(Pilot(f[1].filter(::validChar).take(12),f[2].toIntOrNull()?.coerceIn(0,3)?:0),points,f[3].toDoubleOrNull()?:0.0)
 else null
}
fun List<Record>.encode()=joinToString(","){"${it.points}|${it.player.name}|${it.player.icon}|${it.time}"}
fun List<Record>.ranked()=sortedWith(compareByDescending<Record>{it.points}.thenBy{if(it.time==0.0)999.0 else it.time}).take(5)
val colors=listOf(Color(99,255,223),Color(255,208,121),Color(194,162,255),Color(255,115,133))
fun Dial.tile(x:Int,y:Int,w:Int,h:Int,active:Boolean=false){
 g.color=if(active)Color(15,52,58) else Color(16,31,51)
 g.fillRoundRect(x,y,w,h,22,22)
 g.stroke=BasicStroke(2f);g.color=if(active)mint else Color(43,64,85)
 g.drawRoundRect(x,y,w,h,22,22)
}
fun Dial.badge(x:Int,y:Int,id:Int,r:Int=26){
 val c=colors[id];dot(x,y,r,c);dot(x,y,r-3,ink)
 val n=id+3
 g.color=c
 val p=Polygon()
 repeat(n){val a=it*2*PI/n;p.addPoint(x+(sin(a)*r*.72).roundToInt(),y-(cos(a)*r*.72).roundToInt())}
 g.fillPolygon(p);dot(x,y,r/5,ink)
}
fun Dial.cleanName(name:String,width:Int):String{
 val fm=g.getFontMetrics(Font("Segoe UI",1,26))
 return if(fm.stringWidth(name)<=width)name else name.takeWhileIndexedSafe(fm,width)+"…"
}
fun String.takeWhileIndexedSafe(fm:FontMetrics,w:Int)=indices.map{take(it)}.lastOrNull{fm.stringWidth(it)+30<w}.orEmpty()
fun Dial.welcome(p:Pilot,l:Level,editing:Boolean,ring:Boolean,switching:Boolean,format:Format=Format.SOLO,second:Boolean=false){
 g.color=ink;g.fillRect(0,0,1440,910)
 text("N E U R A L    /    H E I S T",65,68,18,gold)
 tile(435,31,287,67,true)
 text("B    Play booth   /   60s",578,74,23,mint,true)
 text("Nocturne",60,151,74,pale,false,true)
 text("Break into a rotating vault guarded by three AI hunters.",65,206,23)
 text("Steal three prisms and escape before time runs out.",65,243,23)
 for(i in 0..2){
 val y=333+i*124
 tile(63,y-47,659,109)
 when(i){
 0->{g.color=gold;g.drawOval(88,y-22,52,52);g.drawOval(99,y-11,30,30);dot(114,y+30,7,mint)}
 1->jewel(114,y+4,gold,17)
 else->{dot(114,y+4,23,red);dot(114,y+4,16,ink);dot(114,y+4,8,red)}
 }
 text(listOf("01   Find your route","02   Collect the gold diamonds","03   Lose the hunters")[i],164,y-7,24,gold)
 text(listOf("Glide along rings. Bridges shift every 7 seconds.","All three unlock the gate at the top of the outer ring.","Red eyes cost a shield. Press 1 to send a decoy.")[i],164,y+31,20,pale)
 }
 text("M    GAME MODE     /     "+(if(format==Format.SOLO||format==Format.CAMPAIGN)"1 PLAYER" else "2 PLAYERS   ·   SHARED KEYBOARD"),65,696,17,mint)
 Format.entries.forEachIndexed{i,f->
 val x=64+i*132;tile(x,717,124,58,f==format)
 text(f.title,x+62,754,18,if(f==format)mint else pale,true)
 }
 text(if(format==Format.SOLO)if(ring)"Left / Right orbit. Z turns inward. X turns outward." else "Follow the mint arrows to steer." else format.rule,65,809,17,muted)
 text("H   Illustrated guide          L   Leaderboard",65,857,22,gold)
 tile(770,52,604,803)
 text("PLAYER SETUP",812,107,18,mint)
 text(if(second)"Player 2" else if(format!=Format.SOLO&&format!=Format.CAMPAIGN)"Player 1" else if(switching)"New player" else "Choose your pilot",810,165,38,pale,false,true)
 text("Nickname   /   up to 12 characters",812,217,19,muted)
 tile(810,238,522,76,editing)
 badge(855,276,p.icon)
 text(cleanName(p.name,295)+(if(editing)"|" else ""),900,285,25)
 text(if(editing)"Enter: done" else "Edit",1264,283,18,mint,true)
 text("Pick an emblem",812,360,19,muted)
 repeat(4){i->val x=810+134*i;tile(x,379,119,84,i==p.icon);badge(x+59,421,i,29)}
 text("Starting difficulty",812,513,21,pale)
 Level.entries.forEachIndexed{i,v->
 val x=810+178*i;tile(x,536,166,94,v==l)
 text("F${i+1}   "+v.label,x+83,575,22,if(v==l)mint else pale,true)
 text("${(100*v.speed).roundToInt()}% speed",x+83,606,17,muted,true)
 }
 text("C   Controls",812,682,20,pale)
 tile(960,648,177,54,ring);tile(1148,648,184,54,!ring)
 text("Ring",1048,683,21,if(ring)mint else pale,true)
 text("Screen",1240,683,21,if(!ring)mint else pale,true)
 text(if(switching)"Esc goes back. Continue replaces the run." else if(ring)"Orbit continuously. Turn at the next bridge." else "Steer by direction or click a destination.",812,732,18,muted)
 g.color=gold;g.fillRoundRect(810,751,522,70,18,18)
 text(if(second)"ENTER    View controls" else if(format==Format.CAMPAIGN)"ENTER    Campaign map" else if(format==Format.SOLO)"ENTER    Continue to board" else "ENTER    Set up Player 2",1071,796,25,ink,true)
}
fun Dial.ranking(p:Pilot,l:Level,rows:List<Record>){
 g.color=ink;g.fillRect(0,0,1440,910)
 text("N O C T U R N E    /    LOCAL RECORDS",136,70,17,gold)
 text("Leaderboard",131,147,57,pale,false,true)
 badge(1010,114,p.icon,31);text(cleanName(p.name,235),1061,123,24,mint)
 Level.entries.forEachIndexed{i,v->
 val x=135+i*395;tile(x,190,378,70,l==v)
 text(v.label+"    /    ${(v.speed*100).roundToInt()}%",x+189,234,24,if(l==v)mint else muted,true)
 }
 for((x,t) in listOf(180 to "RANK",350 to "PILOT",826 to "GAME TIME",1115 to "POINTS"))text(t,x,315,17,muted)
 repeat(5){i->
 val y=338+i*89;val a=rows.getOrNull(i)
 tile(135,y,1168,76,a!=null&&a.player==p)
 val c=if(a==null)muted else listOf(gold,pale,Color(235,160,116),muted,muted)[i]
 text("0${i+1}",203,y+47,25,c,true)
 if(a!=null){
 badge(301,y+38,a.player.icon)
 text(cleanName(a.player.name,350),350,y+47,25,pale)
 if(a.player==p)text("YOU",715,y+45,16,mint)
 text(if(a.time>0)"%.2f s".format(a.time) else "—",832,y+46,22,muted)
 text("%,d".format(a.points),1153,y+48,29,c,true)
 }else text(if(i==0)"Escape with all three prisms to claim first place." else "Open spot",350,y+46,20,muted)
 }
 text("Top five escapes on this PC    /    Left and Right switch levels",137,842,20,muted)
 text("L    Close",1170,842,22,gold)
}
