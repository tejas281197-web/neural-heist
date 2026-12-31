const cyan='#45f6ee',pink='#ff506e',gold='#ffcb63',purple='#ba93ff',white='#eff4ff',grey='#92a6c8'
const dirs=[-16,1,16,-1], names=['inward','clockwise','outward','counterclockwise']
const near=(x,t,prev)=>edges[x].filter(d=>d!==-prev).sort((a,b)=>dist[x+a][t]-dist[x+b][t])[0]||-prev
const walk=(x,t,n)=>{let path=[x];while(n--&&x!==t){x+=near(x,t,0);path.push(x)}return path}
const actor=(x,d=0)=>({x,d,from:x,at:-1,period:0.2})
let edges,dist
const pos=x=>nodes[x]
function generate(seed){
 let z=seed>>>0
 function random(){z=(Math.imul(z,1664525)+1013904223)>>>0;return z/4294967296}
 edges=nodes.map(()=>[])
 let parent=nodes.map((_,i)=>i)
 function root(i){while(parent[i]!==i)i=parent[i];return i}
 let pool=links.slice()
 for(let i=pool.length-1;i>0;i--){let j=Math.floor(random()*(i+1));[pool[i],pool[j]]=[pool[j],pool[i]]}
 function join(a,b){edges[a].push(b-a);edges[b].push(a-b);parent[root(a)]=root(b)}
 for(let [a,b] of pool)if(root(a)!==root(b))join(a,b)
 for(let [a,b] of pool)if(!edges[a].includes(b-a)&&(edges[a].length<2||edges[b].length<2||random()<.14))join(a,b)
 dist=nodes.map((_,start)=>{
   let q=[start],cost=nodes.map(()=>999);cost[start]=0
   for(let i of q)for(let d of edges[i])if(cost[i+d]===999){cost[i+d]=cost[i]+1;q.push(i+d)}
   return cost
 })
}
function point(a,t){let p=pos(a.from),q=pos(a.x),f=Math.min(1,(t-a.at)/a.period);return q.map((v,i)=>p[i]+(v-p[i])*f)}
function move(a,d,t,period){a.from=a.x;a.d=d;a.x+=d;a.at=t;a.period=period}
function fresh(seed=1){
 generate(seed)
 const cores=[2+(seed%6),48+((seed>>>8)%7),89+((seed>>>16)%6)]
 return {seed,goal:null,t:0,p:actor(40),bots:[actor(32),actor(60),actor(84)],cores,dots:edges.flatMap((e,i)=>i%4===2&&![...cores,80,40].includes(i)?[i]:[]),hp:3,energy:70,score:0,counts:[1,1,1,1],seen:40,shield:2,link:0,dark:0,ghost:null,fooled:0,log:[],routes:[],queue:0,end:'',next:0,cd:[0,0,0],trail:[],bait:0}
}
function log(s,msg){s.log.push({time:s.t,msg})}
function power(s,i){
 let cost=[25,35,15][i]
 if(s.end||s.energy<cost||s.t<s.cd[i])return false
 s.energy-=cost;s.cd[i]=s.t+[6,8,5][i]
 if(i===0){s.ghost={...actor(s.p.x,s.p.d),until:s.t+4};s.bait++;log(s,'Decoy sent · false signal active')}
 if(i===1){s.dark=s.t+3;log(s,'Blackout · tracking suspended')}
 if(i===2){s.link=s.t+4;log(s,'Mind Link · showing hunter plans')}
 return true
}
function predict(s){
 let x=s.seen,d=s.last||0,first=0,confidence=0
 for(let i=0;i<4;i++){
  let options=edges[x].filter(v=>v!==-d)
  let weight=v=>s.counts[dirs.indexOf(v)]+(v===d?1:0)
  d=options.sort((a,b)=>weight(b)-weight(a))[0]
  if(!first&&options.length>1){first=d;confidence=Math.round(100*weight(d)/options.reduce((n,v)=>n+weight(v),0))}
  x+=d
 }
 return {x,first,confidence}
}
function step(s){
 if(s.end)return
 s.t=Math.round((s.t+.025)*1000)/1000
 let {p,bots,t}=s
 if(t>=90){s.end='Time expired';log(s,s.end);return}
 if(t>=p.at+p.period){
  if(s.goal===p.x){s.goal=null;p.d=0;s.queue=0}
  if(s.goal!==null)s.queue=near(p.x,s.goal,0)
  let opts=edges[p.x],d=opts.includes(s.queue)?s.queue:opts.includes(p.d)?p.d:0
  if(d){
   if(d===s.queue)s.queue=0
   if(t>=s.dark&&opts.length>2)s.counts[dirs.indexOf(d)]++
   s.trail.unshift(p.x);s.trail.length=Math.min(5,s.trail.length)
   move(p,d,t,.32)
   if(s.dots.includes(p.x)){s.dots.splice(s.dots.indexOf(p.x),1);s.energy=Math.min(100,s.energy+12);s.score+=10}
   if(s.cores.includes(p.x)){s.cores.splice(s.cores.indexOf(p.x),1);s.score+=500;log(s,s.cores.length?'Core secured · +500':'Exit open · top gate')}
   if(!s.cores.length&&p.x===80){s.end='Vault breached';s.score+=Math.ceil((90-t)*20);log(s,s.end);return}
  }
 }
 if(t>=s.dark){s.seen=p.x;s.last=p.d}
 let g=s.ghost
 if(g&&t>=g.until)s.ghost=g=null
 if(g&&t>=g.at+g.period)move(g,edges[g.x].find(v=>v===g.d)||edges[g.x].find(v=>v!==-g.d),t,.32)
 let pred=predict(s)
 for(let i=0;i<3;i++){
  let b=bots[i]
  if(t<b.stun)continue; if(t>.8&&t>=b.at+b.period){
   let lure=g&&i<Math.max(1,2-s.fooled)
   let guard=[...s.cores].sort((a,b)=>dist[pred.x][a]-dist[pred.x][b])[0]??80
   let target=lure?g.x:i===0?s.seen:i===1?pred.x:dist[b.x][guard]>4?guard:pred.x
   let d=near(b.x,target,b.d)
   move(b,d,t,[.4,.425,.45][i])
   s.routes[i]=walk(b.x,target,6)
   if(i===1&&t>=s.next){
    log(s,lure?'Oracle follows the false signal':pred.first?'Oracle bets '+names[dirs.indexOf(pred.first)]+' · '+pred.confidence+'%':'Oracle tracks the corridor')
    s.next=t+2
   }
  }
  let close=a=>{let [x,y]=point(a,t),[u,v]=point(b,t);return Math.hypot(x-u,y-v)<24}
  if(g&&close(g)){s.ghost=g=null;s.fooled++;s.score+=150;log(s,'Decoy caught · +150');b.stun=t+1.5;b.d=-b.d;continue}
  if(t>=s.shield&&close(p)){
   s.hp--;s.shield=t+3;log(s,'Contact · shield lost')
   if(!s.hp){s.end='Signal lost';return}
   s.p=actor(40);s.goal=null;s.queue=0;s.trail=[];s.energy=Math.max(35,s.energy);break
  }
 }
}
function pilot(s){
 let p=s.p,goal=[...s.cores].sort((a,b)=>dist[p.x][a]-dist[p.x][b])[0]??80
 if(s.t>=p.at+p.period-.025){
 s.queue=near(p.x,goal,0)
 if(s.t>1&&s.t<1.5)power(s,2)
 if(s.t>2&&s.bots.some(b=>dist[p.x][b.x]<5))power(s,0)
 if(s.t>5&&s.t<5.3)power(s,1)
 }
}
