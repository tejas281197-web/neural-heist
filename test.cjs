const fs=require('fs'),assert=require('node:assert/strict')
eval(['routes','game','booth','render'].map(n=>fs.readFileSync(n+'.js','utf8')).join('\n')+`
let controls=fresh(4)
for(let x=0;x<96;x++){
 controls.p=actor(x)
 for(let key=0;key<4;key++){
 let v=screenExit(controls,key)
 if(v===undefined)continue
 assert(controls.map.adj[x].includes(v))
 let [a,b]=pos(x),[u,w]=pos(v)
 assert([b-w,u-a,w-b,a-u][key]>0)
 }
}
controls.p=actor(72);assert.equal(screenExit(controls,1),71);assert.equal(screenExit(controls,3),73)
steer(controls,1)
for(let i=0;i<18;i++)step(controls)
assert.equal(controls.p.x,69)
steer(controls,1)
for(let i=0;i<12;i++)step(controls)
assert.equal(controls.p.x,69)
steer(controls,2);step(controls);assert.equal(controls.p.x,70)
let pace=fresh(4);steer(pace,1)
for(let i=0;i<7;i++)step(pace)
assert.equal(pace.p.x,71)
step(pace);assert.equal(pace.p.x,70)
assert.equal(pace.p.at,.2)
for(let i=0;i<105;i++)step(pace)
assert.equal(pace.p.x,71)
controls.p=actor(64);assert.equal(screenExit(controls,1),65)
controls.p=actor(68);assert.equal(screenExit(controls,0),67)
controls.p=actor(76);assert.equal(screenExit(controls,0),77)
console.log('PASS screen direction, continuous orbit, stop and reverse')
let flip=fresh(4)
for(let x=0;x<96;x++)for(let y of flip.map.adj[x])for(let fraction of [.05,.25,.5,.9]){
 flip.p=actor(x);move(flip.p,y,0,travelTime);flip.t=fraction*travelTime
 const before=point(flip.p,flip.t)
 steer(flip,backKey(flip.p))
 assert.equal(flip.p.x,x)
 assert(Math.abs(flip.p.at+travelTime-2*flip.t)<1e-8)
 assert(point(flip.p,flip.t).every((v,i)=>Math.abs(v-before[i])<1e-7))
 reverseShip(flip);assert.equal(flip.p.x,y)
}
console.log('PASS mid-edge reversals on every ring and bridge, position and timing')
let curved=fresh(4)
steer(curved,1)
for(let i=0;i<31;i++)step(curved)
assert.notEqual(backKey(curved.p),3)
let x1=curved.p.x,x0=curved.p.from
steer(curved,3)
assert.equal(curved.p.x,x0);assert.equal(curved.drive,3)
steer(curved,1)
assert.equal(curved.p.x,x1);assert.equal(curved.drive,1)
reverseShip(curved);assert.equal(curved.p.x,x0)
console.log('PASS opposite movement key after curve and independent X')
let boards=new Set()
for(let i=0;i<1000;i++){
 let s=fresh(i)
 boards.add(JSON.stringify(s.bridges))
 spin(s,i%5,i%2?1:-2)
 assert(s.map.dist[0].every(x=>x<999))
 assert(s.map.adj.every((a,x)=>a.length>=2&&a.every(y=>s.map.adj[y].includes(x))))
}
assert.equal(boards.size,1000)
let s=fresh(5)
while(!s.end)step(s)
assert.equal(s.end,'Signal lost');s=fresh(1);while(!s.end){pilot(s);step(s)};assert(s.switched);assert.equal(s.end,'Heist complete');assert(s.fooled);
assert(shouldRank(true,'play',s));assert(!shouldRank(true,'demo',s));assert(!shouldRank(false,'play',s))
assert.equal(resetDelay(true,'done'),15000);assert.equal(resetDelay(false,'done'),0)
let b=cleanBoard(null,'day1')
for(let k=0;k<20;k++)b=rankRun(b,{...s,score:100*k})
assert.equal(b.count,20);assert.equal(b.top.length,10);assert.equal(b.top[0].points,1900)
assert.equal(cleanBoard(b,'day2').count,0)
assert.deepEqual(cleanBoard({day:'day1',count:1,top:[null,{}]},'day1').top,[])
for(let i=0;i<200;i++){
 const run=playerState(i,true,false,false,[20,20,3,5])
 assert.deepEqual(run.counts,[1,1,1,1]);assert.equal(run.score,0);assert.equal(run.log.length,0)
 while(!run.end){pilot(run);step(run)}
}
assert.deepEqual(playerState(0,false,false,false,[2,4,3,6]).counts,[2,4,3,6])
console.log('PASS 200 booth resets, ranking, daily rollover, adaptive isolation, corrupted rows')

s=fresh(1);assert(power(s,2));assert(s.bluff);assert(!power(s,2))
assert(power(s,3));assert.equal(s.energy,45);assert(power(s,1));s.goal=4
for(let i=0;i<40;i++)step(s)
assert.equal(s.seen,72)
s=fresh(2);assert(power(s,2));assert(!s.bluff)
s.t=89.975;step(s);assert.equal(s.end,'Time expired')
for(let j=0;j<50;j++){
 s=fresh(j)
 while(!s.end){pilot(s);step(s);assert(s.energy>=0&&s.energy<=100)}
}
console.log('PASS 1000 connected vaults, 50 runs, powers, feints, cooldown, expiry and demo')
`)
