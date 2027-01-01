import kotlin.math.*

// Each row covers the inner, middle and outer pair of rings.
// Both effects on a paired prism must overlap at pickup.
val defenses=listOf(
 "3 - -","- 1 -","2 - -","- - 5","4 3 -","1 - 2",
 "3 1 -","- 5 2","4 - 1","6 3 -","2 4 5","3 6 1",
 "5 1 4","2 6 3","13 4 5","26 1 3","45 2 6","36 15 4",
 "14 5 26","35 12 6","46 3 15","25 4 13","16 35 2","34 26 15",
 "12 34 56","15 26 34","36 14 25","45 23 16","24 56 13","35 16 24")
val namesOfPowers=listOf("Echo","Veil","Scan","Shift","Pulse","Ward")
val guards=listOf("Twin sensor","Camera","Cipher","Phase gate","Sentry","Laser grid")
val instructions=listOf("Keep a decoy alive away from you","Stay invisible as you collect","Collect while Scan is active","Shift within 4 steps of the gate","Stun the sentry within 4 steps","Cross while Ward is active")
val waves=mapOf(6 to "3 4 5",12 to "2 4 5",18 to "12 46 35",24 to "16 23 45",30 to "46 25 13")
fun codes(n:Int,phase:Int=1)=(if(phase==2)waves.getValue(n) else defenses[n-1]).split(" ")
fun Vault.requirements(node:Int):List<Int>{
 if(stage==0)return emptyList()
 return codes(stage,phase)[ring(node)/2].filter{it.isDigit()}.map{it-'1'}
}
fun Vault.missing(node:Int)=requirements(node).filterNot{k->
 when(k){
  0->ghost?.let{it.until>t && it.x!=node}==true
  1->dark>t
  2->link>t
  3->aligned[node]>t
  4->disabled[node]>t
  else->wardUntil>t
 }
}
fun Vault.suppress(k:Int){
 for(x in cores)if(k in requirements(x)&&map.dist[p.x][x]<=4){
  if(k==3)aligned[x]=t+4 else disabled[x]=t+2.5
 }
}
fun Vault.closestLock():Int? {
 val target=goal
 if(target!=null && target in cores && requirements(target).isNotEmpty())return target
 return cores.filter{requirements(it).isNotEmpty()}.minByOrNull{map.dist[p.x][it]}
}
fun Vault.hint():List<String>{
 val x=closestLock()?:return emptyList()
 val need=missing(x)
 val d=map.dist[p.x][x]
 val keys=requirements(x).joinToString(" + "){(it+1).toString()}
 val title="Prism $keys    /    "+if(d==0)"Here" else "$d steps away"
 if(need.isEmpty())return listOf(title,"Open now. Collect before effects expire.","G   Defense guide")
 return listOf(title)+need.map{k->
 val wait=(if(k<4)cd[k] else special[k-4])-t
 val cost=intArrayOf(20,30,15,20,25,25)[k]
 val msg=when{
    wait>0->"Ready in ${ceil(wait).toInt()}s"
    energy<cost->"Need $cost energy"
    k in 3..4 && d>4->"Get within 4 steps"
    else->listOf("Split the sensor","Hide from camera","Read the cipher","Align the gate","Stun the sentry","Block the laser")[k]
 }
 "${k+1}   ${namesOfPowers[k]}   /   $msg"
 }+if(need.size==1)listOf("G   Defense guide")else emptyList()
}
fun Dial.defenseGuide(){
 g.color=ink;g.fillRect(0,0,1440,910)
 text("N O C T U R N E     /     CAMPAIGN",80,72,18,gold)
 text("Prism defenses",76,147,55,pale,false,true)
 text("Numbers on a prism are ability keys. For a pair, keep both effects active as you reach it.",80,198,25)
 for(i in 0..5){
  val x=80+650*(i%2);val y=240+157*(i/2)
  tile(x,y,625,137)
  badge(x+58,y+66,i%4)
  text("${i+1}    ${namesOfPowers[i]}    /    ${guards[i]}",x+109,y+52,25,mint)
  text(instructions[i]+".",x+109,y+96,21)
 }
 text("Example    /    3 + 5    Scan on approach, then Pulse within four steps. Collect within 2.5 seconds.",80,757,21,gold)
 text("Sparks restore 14 energy. You also regain 5 per game second. Boss phase two resets cooldowns.",80,796,20,muted)
 text("G    Close guide",80,863,22,mint)
}
fun Dial.prismMark(s:Vault,i:Int,x:Int,y:Int){
 val keys=s.requirements(i)
 if(keys.isEmpty())return
 val label=keys.joinToString("+"){(it+1).toString()}
 val c=if(s.missing(i).isEmpty())mint else gold
 val width=if(keys.size==1)26 else 48
 val top=if(y<120)y+18 else y-43
 g.color=ink;g.fillRoundRect(x-width/2,top,width,25,8,8)
 g.stroke=java.awt.BasicStroke(1.5f);g.color=c;g.drawRoundRect(x-width/2,top,width,25,8,8)
 text(label,x,top+19,18,c,true)
}

// Automated play uses ordinary routing, costs, cooldowns and pickups.
fun tacticalPilot(v:Vault){
 if(v.goal==null)v.goal=v.cores.minByOrNull{v.map.dist[v.p.x][it]}?:80
 val node=v.goal!!
 if(node !in v.cores || v.map.dist[v.p.x][node]>2)return
 for(k in v.missing(node)){
    if(k<4)power(v,k)else campaignPower(v,k-4)
 }
}

fun checkDefenses(){
 var pairs=0
 for(n in 1..30){
    val noPowers=stage(n)
    while(noPowers.end==""){
        if(noPowers.goal==null)noPowers.goal=noPowers.cores.minByOrNull{noPowers.map.dist[noPowers.p.x][it]}?:80
        step(noPowers)
    }
    check(noPowers.end!="Heist complete")
    for(wave in 1..if(boss(n))2 else 1){
        val raw=stage(n)
        raw.phase=wave
        val locked=raw.cores.filter{raw.requirements(it).isNotEmpty()}
        check(locked.isNotEmpty())
        for(x in locked){
            raw.p=actor(x)
            advancePlayer(raw)
            check(x in raw.cores)
            val keys=raw.requirements(x)
            if(keys.size==2){
                pairs++
                for(k in keys){
                    val one=stage(n)
                    one.phase=wave
                    one.p=actor(x)
                    if(k<4)power(one,k)else campaignPower(one,k-4)
                    if(k==0)one.ghost!!.x=turn(x,1)
                    check(k !in one.missing(x))
                    advancePlayer(one)
                    check(x in one.cores)
                }
            }
            val expired=stage(n)
            expired.phase=wave
            expired.p=actor(x)
            for(k in keys)if(k<4)power(expired,k)else campaignPower(expired,k-4)
            expired.t=6.0
            advancePlayer(expired)
            check(x in expired.cores)
        }
    }
 }
 for(k in 3..4){
    val v=stage(if(k==3)5 else 4)
    val node=v.cores.first{k in v.requirements(it)}
    v.p=actor((0..95).first{v.map.dist[it][node]>5})
    if(k==3)power(v,k)else campaignPower(v,0)
    check(k in v.missing(node))
 }
 println("Movement-only runs blocked in all 30 vaults. Tested both missing halves of $pairs pairs, expiry and range.")
}

