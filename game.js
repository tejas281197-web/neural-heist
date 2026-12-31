const theta=Math.PI/8,polar=(r,k)=>[480+r*Math.sin(k*theta),455-r*Math.cos(k*theta)*.942]
const pos=i=>polar(105+ring(i)*58,i%16)
const ring=i=>i>>4, turn=(i,n)=>16*ring(i)+((i+n+160)%16)
const direction=(i,j)=>ring(i)!==ring(j)?(j>i?2:0):turn(i,1)===j?1:3
const actor=x=>({x,from:x,at:-1,d:-1,period:.3,stun:0})
function layout(s){
 const adj=hoops.map(a=>a.slice())
 s.bridges.forEach((row,r)=>row.forEach(k=>{let x=r*16+k;adj[x].push(x+16);adj[x+16].push(x)}))
 const dist=adj.map((_,x)=>{
  let q=[x],cost=Array(96).fill(999);cost[x]=0
  for(let i of q)for(let j of adj[i])if(cost[j]===999){cost[j]=cost[i]+1;q.push(j)}
  return cost
 })
 return {adj,dist}
}
function fresh(seed=1,memory=[1,1,1,1]){
 let z=seed>>>0
 const pick=n=>{z=(Math.imul(z,1664525)+1013904223)>>>0;return Math.floor(z/4294967296*n)}
 let bridges=Array.from({length:5},()=>patterns[pick(patterns.length)].slice())
 let cores=[2+pick(5),44+pick(4),84+pick(4)]
 let s={seed,bridges,cores,t:0,p:actor(72),bots:[actor(28),actor(51),actor(93)],dots:hoops.flatMap((_,i)=>i%5===1&&![...cores,80,72].includes(i)?[i]:[]),goal:null,drive:-1,queue:-1,hp:3,energy:80,score:0,counts:memory.slice(),seen:72,last:1,shield:3,link:0,dark:0,ghost:null,fooled:0,log:[],routes:[],cd:[0,0,0,0],end:'',next:0,trail:[],shift:7,band:pick(5),rot:[0,0,0,0,0],spin:null,reads:0,bluff:false,forecast:[],flashes:[]}
 s.map=layout(s);return s
}
function log(s,msg){s.log.push({time:s.t,msg})}
function path(s,x,target,limit=96,avoid=-1){
 let a=[x],{adj,dist}=s.map
 while(x!==target&&limit-->0){
 let candidates=adj[x].filter(v=>v!==avoid);avoid=-1
 let j=candidates.reduce((u,v)=>dist[u][target]<=dist[v][target]?u:v)
 a.push(j);x=j
 }
 return a
}
function spin(s,r,step){
 s.rot[r]+=step;s.spin={r,step,at:s.t}
 s.bridges[r]=s.bridges[r].map(k=>(k+step+16)%16)
 s.map=layout(s)
 log(s,'Ring '+(r+1)+(step<0?' reversed':' advanced')+' · bridges rerouted')
}
function power(s,i){
 let cost=[20,30,15,20][i]
 if(s.end||s.energy<cost||s.t<s.cd[i]||!cost)return false
 s.energy-=cost;s.cd[i]=s.t+[5,8,6,4][i]
 if(i===0){s.ghost={...actor(s.p.x),d:s.p.d,until:s.t+5};log(s,'Echo launched · hunters split')}
 if(i===1){s.dark=s.t+3;log(s,'Veil active · last signal frozen')}
 if(i===2){
 s.link=s.t+4;s.reads++;s.switched=false
 s.bluff=(s.seed+s.reads+s.fooled)%3!==0
 s.forecast=s.bots.map((b,j)=>path(s,b.x,s.routes[j]?.at(-1)??s.seen,6))
 log(s,'Oracle noticed your scan · watch for a feint')
 }
 if(i===3){spin(s,s.band,-2);s.shift=s.t+7;s.band=(s.band+2)%5}
 return true
}
function predict(s){
 let x=s.seen,last=s.last,confidence=0,choice
 for(let i=0;i<5;i++){
 let opts=s.map.adj[x].filter(v=>direction(x,v)!==(last+2)%4)
 let w=v=>s.counts[direction(x,v)]+(direction(x,v)===last?1:0)
 let j=opts.sort((a,b)=>w(b)-w(a))[0]
 if(opts.length>1&&!confidence){confidence=Math.round(100*w(j)/opts.reduce((n,v)=>n+w(v),0));choice=direction(x,j)}
 last=direction(x,j);x=j
 }
 return {x,confidence,choice}
}
function move(a,x,t,period){a.d=direction(a.x,x);a.from=a.x;a.x=x;a.at=t;a.period=period}
// Project each legal exit onto the requested screen axis. Ignore nearly sideways exits.
function screenExit(s,key){
 if(key<0)return
 const [x,y]=pos(s.p.x)
 let best=.5,result
 for(const v of s.map.adj[s.p.x]){
  const [u,w]=pos(v),dx=u-x,dy=w-y
  const alignment=[-dy,dx,dy,-dx][key]/Math.hypot(dx,dy)
  if(alignment>best){best=alignment;result=v}
 }
 return result
}
const travelTime=.175
function reverseShip(s){
 const p=s.p
 if(p.from===p.x)return
 s.goal=null;s.queue=-1
 if(s.t<p.at+p.period){
  // Mirror elapsed time as well as the endpoints to preserve the exact position.
  const elapsed=s.t-p.at
  ;[p.from,p.x]=[p.x,p.from]
  p.at=s.t-(p.period-elapsed)
  p.d=direction(p.from,p.x)
  s.trail.shift()
 }else{
  if(!s.map.adj[p.x].includes(p.from))return
  move(p,p.from,s.t,travelTime)
 }
 s.drive=s.drive>=0?(s.drive^2):(backKey(p)^2)
}
function backKey(p){
 const [x,y]=pos(p.from),[u,v]=pos(p.x)
 return Math.abs(x-u)>Math.abs(y-v)?(x>u?1:3):(y>v?2:0)
}
function steer(s,key){
 if(s.p.from!==s.p.x&&s.t<s.p.at+s.p.period&&(key===backKey(s.p)||(s.drive>=0&&key===(s.drive^2)))){
  reverseShip(s);s.drive=key;return
 }
 s.goal=null
 if(s.drive===key||s.queue===key){s.drive=-1;s.queue=-1;return}
 s.queue=key;s.turnUntil=s.t+.45
}
function step(s){
 if(s.end)return
 s.t=Math.round((s.t+.025)*1000)/1000
 let {p,bots,t}=s
 if(t>=90){s.end='Time expired';return}
 if(t>=s.shift){spin(s,s.band,1);s.band=(s.band+2)%5;s.shift=t+7}
 if(s.link&&t>=s.link){log(s,s.switched?'Scan ended · Oracle changed its target':'Scan ended · no feint');s.link=0;s.bluff=false}
 let {adj,dist}=s.map
 if(t+1e-8>=p.at+p.period){
 if(s.dots.includes(p.x)){s.dots=s.dots.filter(x=>x!==p.x);s.energy=Math.min(100,s.energy+14);s.score+=20}
 if(s.cores.includes(p.x)){s.cores=s.cores.filter(x=>x!==p.x);s.score+=500;s.energy=Math.min(100,s.energy+20);s.flashes.push({x:p.x,t});log(s,s.cores.length?'Prism secured · +500':'Exit unlocked · twelve o’clock')}
 if(!s.cores.length&&p.x===80){s.end='Heist complete';s.score+=Math.ceil((90-t)*20);return}
 if(s.goal===p.x){s.goal=null;p.d=-1;s.queue=-1}
 let next
 if(s.goal!==null)next=path(s,p.x,s.goal,1)[1]
 else{
  if(s.queue>=0){
   next=screenExit(s,s.queue)
   if(next!==undefined){s.drive=s.queue;s.queue=-1}
   else if(s.t>=s.turnUntil||s.drive<0)s.queue=-1
  }
  if(next===undefined&&s.drive>=0){
   next=adj[p.x].find(x=>direction(p.x,x)===p.d)
   if(next===undefined)s.drive=-1
  }
 }
 if(next!==undefined){

 if(t>=s.dark&&adj[p.x].length>2)s.counts[direction(p.x,next)]++
 s.trail.unshift(p.x);s.trail.length=Math.min(4,s.trail.length)
 move(p,next,t,travelTime)
 }
 }
 if(t>=s.dark){s.seen=p.x;s.last=p.d<0?1:p.d}
 let g=s.ghost
 if(g&&t>=g.until)s.ghost=g=null
 if(g&&t+1e-8>=g.at+g.period)move(g,adj[g.x].find(x=>direction(g.x,x)===g.d)??turn(g.x,1),t,travelTime)
 let pred=predict(s)
 for(let i=0;i<3;i++){
 let b=bots[i]
 if(t<b.stun)continue
 if(t>1.5&&t>=b.at+b.period){
 let lure=g&&i<Math.max(1,2-s.fooled)
 let guard=s.cores.slice().sort((a,b)=>dist[pred.x][a]-dist[pred.x][b])[0]??80
 let future=s.bridges[s.band].map(k=>16*s.band+(k+1)%16).sort((a,b)=>dist[a][s.seen]-dist[b][s.seen])[0]
 let feint=i===1&&s.bluff&&t>s.link-3&&t<s.link
 let normal=lure?g.x:i===0?s.seen:i===1?pred.x:s.shift-t<2?future:dist[b.x][guard]>3?guard:pred.x
 let target=feint?(guard===normal?s.seen:guard):normal
 if(feint&&target!==normal)s.switched=true
 let route=path(s,b.x,target,6,b.from)
 if(route.length===1)route.push(turn(b.x,1))
 s.routes[i]=route;move(b,route[1],t,[.45,.475,.5][i])
 if(i===1&&t>=s.next&&!s.link){
 log(s,lure?'Oracle pursuing echo':pred.confidence?'Oracle predicts '+['inward','clockwise','outward','counterclockwise'][pred.choice]+' · '+pred.confidence+'%':'Oracle tracking your signal')
 s.next=t+2
 }
 }
 let hit=a=>a.x===b.x&&t>=Math.max(a.at+a.period*.65,b.at+b.period*.65)||a.from===b.x&&b.from===a.x&&a.at<=b.at+b.period&&b.at<=a.at+a.period
 if(g&&hit(g)){s.ghost=g=null;s.fooled++;s.score+=150;b.stun=t+2;log(s,'Echo intercepted · +150');continue}
 if(t>=s.shield&&hit(p)){
 s.hp--;s.shield=t+3;log(s,'Signal hit · shield lost')
 if(!s.hp){s.end='Signal lost';return}
 s.p=actor(72);s.drive=-1;s.goal=null;s.queue=-1;s.trail=[];s.energy=Math.max(35,s.energy);break
 }
 }
}
function pilot(s){
 let {p,t,map:{dist}}=s
 if(t>2&&t<2.1)power(s,2)
 if(t>4&&s.bots.some(b=>dist[p.x][b.x]<4))power(s,0)
 if(t>8&&t<8.1)power(s,3)
 if(t>11&&t<11.1)power(s,1)
 if(s.goal===null)s.goal=s.cores.slice().sort((a,b)=>dist[p.x][a]-dist[p.x][b])[0]??80
}
