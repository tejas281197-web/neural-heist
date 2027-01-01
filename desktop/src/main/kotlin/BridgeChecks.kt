import com.badlogic.gdx.Input.Keys.*

fun checkBridges(){
 val solo=GameWindow(null)
 solo.mode="Practice"
 solo.ringMode=true
 val pair=Match(Format.RACE,listOf(Pilot(),Pilot()),Level.NORMAL,1.0)
 pair.key(ENTER)
 var total=0
 for(player in 0..2){
 val v=if(player==0)solo.s else pair.boards[player-1]
 fun press(k:Int){if(player==0)solo.key(k) else pair.key(k)}
 for(row in 0..4)for(sector in v.bridges[row])for(inward in listOf(true,false)){
 val start=(row+if(inward)1 else 0)*16+sector
 val end=start+if(inward)-16 else 16
 val turns=when(player){
 1->listOf(if(inward)W else S)
 else->if(inward)listOf(UP,Z)else listOf(DOWN,X)
 }
 for(key in turns)for(sign in listOf(-1,1))for(change in listOf(false,true)){
 v.p=actor(start);v.drive=-1;v.queue=-1;v.t=0.0;v.end="";v.cores=arrayOf(6,44,86)
 fun horizontal(dir:Int)=if(player==1){if(dir==1)D else A}else if(dir==1)RIGHT else LEFT
 press(horizontal(sign));press(key);press(horizontal(sign))
 advancePlayer(v);check(v.p.x==end)
 v.t=.075;press(key)
 if(change)press(horizontal(-sign))
 check(v.p.x==end && v.queue == -1)
 v.t=SPEED;advancePlayer(v)
 check(v.p.x==turn(end,if(change)-sign else sign))
 total++
 }
 }
 }
 val v=solo.s
 val at=16+v.bridges[0][0]
 v.p=actor(at);v.t=0.0;v.drive=-1;v.queue=-1;v.end=""
 solo.key(Z);advancePlayer(v);check(v.p.x==at-16)
 v.t=.075;solo.key(X);check(v.p.x==at)
 v.t=.15;advancePlayer(v);check(v.p.x==turn(at,1))
 println("$total bridge crossings passed, including exit changes, repeated inputs, solo and both players")
}
