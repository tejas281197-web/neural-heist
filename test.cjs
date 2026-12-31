const assert=require('node:assert/strict'),fs=require('node:fs')
eval(fs.readFileSync('routes.js','utf8')+'\n'+fs.readFileSync('game.js','utf8')+`
edges.forEach((e,i)=>{if(e.length)assert(dist[i][97]<999); for(let d of e)assert(edges[i+d].includes(-d))})
let s=fresh()
assert(power(s,0));assert(!power(s,0));assert.equal(s.energy,45)
assert(power(s,1));assert(!power(s,2));s.queue=1
for(let i=0;i<30;i++)step(s)
assert.equal(s.seen,97);assert.notEqual(s.p.x,97)
s=fresh();s.counts=[1,50,1,1];assert.equal(predict(s).first,1)
s.t=89.975;step(s);assert.equal(s.end,'Time expired')
s=fresh()
while(!s.end){pilot(s);step(s)}
assert.equal(s.end,'Vault breached');assert.equal(s.p.x,194);assert.equal(s.cores.length,0);assert(s.fooled>0)
for(let j=0;j<20;j++){
 s=fresh()
 for(let k=0;k<3601&&!s.end;k++){
 if(k%9===0)s.queue=dirs[(j+k*k)%4]
 if(k%113===0)power(s,(j+k)%3)
 step(s);assert(s.energy>=0&&s.energy<=100)
 }
 assert(s.end)
}
console.log('PASS routing, cooldowns, blackout, prediction, expiry, extraction and 20 stress runs')
`)
