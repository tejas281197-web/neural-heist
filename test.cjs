const assert=require('node:assert/strict'),fs=require('node:fs')
eval(fs.readFileSync('routes.js','utf8')+'\n'+fs.readFileSync('game.js','utf8')+`
let layouts=new Set()
for(let seed=0;seed<1000;seed++){
 let v=fresh(seed)
 assert(edges.every(e=>e.length>=2))
 assert(dist[40].every(d=>d<999))
 layouts.add(JSON.stringify(edges))
}
assert.equal(layouts.size,1000)
fresh(1);let first=JSON.stringify(edges);fresh(1);assert.equal(first,JSON.stringify(edges))
edges.forEach((e,i)=>{if(e.length)assert(dist[i][40]<999); for(let d of e)assert(edges[i+d].includes(-d))})
let s=fresh()
assert(power(s,0));assert(!power(s,0));assert.equal(s.energy,45)
assert(power(s,1));assert(!power(s,2));s.queue=edges[40][0]
step(s)
assert.equal(s.seen,40);assert.notEqual(s.p.x,40)
s=fresh();s.counts=[1,50,1,1];assert(predict(s).confidence>0)
s.t=89.975;step(s);assert.equal(s.end,'Time expired')
s=fresh()
while(!s.end){pilot(s);step(s)}
assert.equal(s.end,'Vault breached');assert.equal(s.p.x,80);assert.equal(s.cores.length,0);assert(s.fooled>0)
for(let j=0;j<20;j++){
 s=fresh(j)
 for(let k=0;k<3601&&!s.end;k++){
 if(k%9===0)s.queue=dirs[(j+k*k)%4]
 if(k%113===0)power(s,(j+k)%3)
 step(s);assert(s.energy>=0&&s.energy<=100)
 }
 assert(s.end)
}
console.log('PASS routing, cooldowns, blackout, prediction, expiry, extraction and 20 stress runs')
`)
