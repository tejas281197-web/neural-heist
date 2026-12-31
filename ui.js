const $=q=>document.querySelector(q),canvas=$('canvas'),c=canvas.getContext('2d'),slider=$('input')
const randomSeed=()=>crypto.getRandomValues(new Uint32Array(1))[0]
const requested=new URLSearchParams(location.search).get('vault')
let mode='ready',s=fresh(/^[0-9a-f]{8}$/i.test(requested)?parseInt(requested,16):randomSeed()),frames=[],best=0,ac,muted=true,prev=0,carry=0,pausedFrom
try{best=Number(localStorage.spiralBest)||0}catch{}
function tone(hz){
 if(muted||!ac)return
 let o=ac.createOscillator(),g=ac.createGain()
 o.frequency.value=hz;g.gain.value=.045;g.gain.exponentialRampToValueAtTime(.0001,ac.currentTime+.14)
 o.connect(g).connect(ac.destination);o.start();o.stop(ac.currentTime+.15)
}
function draw(){paint(c,mode==='replay'?frames[+slider.value]:s,mode,best)}
function state(v){
 mode=v;$('#same').hidden=!s.end;$('#review').hidden=v!=='replay';$('#replay').hidden=!s.end;$('#demo').hidden=['play','pause','demo'].includes(v)
 $('#start').textContent=({play:'Pause',demo:'Pause',pause:'Resume',done:'Play again'})[v]||'Start heist'
 draw()
}
function begin(v='play',seed=mode==='ready'?s.seed:randomSeed()){s=fresh(seed);frames=[structuredClone(s)];carry=0;state(v);tone(520)}
function toggle(){
 if(mode==='play'||mode==='demo'){pausedFrom=mode;state('pause')}
 else if(mode==='pause')state(pausedFrom)
 else begin()
}
function key(k){
 if(k===' '||k==='Enter')return toggle()
 if(mode!=='play')return
 let i=['ArrowUp','ArrowRight','ArrowDown','ArrowLeft','w','d','s','a'].indexOf(k)
 if(i>=0){s.goal=null;s.queue=dirs[i%4]}
 let j=['q','e','r'].indexOf(k)
 if(j>=0&&power(s,j))tone(720)
}
onkeydown=e=>{
 if((e.target.closest?.('button,summary')&&e.key==='Enter')||e.target===slider||e.altKey||e.ctrlKey||e.metaKey)return
 if(e.key.startsWith('Arrow')||e.key===' ')e.preventDefault()
 if(!e.repeat)key(e.key.length===1?e.key.toLowerCase():e.key)
}
onblur=()=>{if(mode==='play'||mode==='demo')toggle()}
$('#start').onclick=()=>toggle()
$('#demo').onclick=()=>begin('demo',1)
$('#same').onclick=()=>begin('play',s.seed)
$('#copy').onclick=async()=>{let u=new URL(location.href);u.searchParams.set('vault',s.seed.toString(16).padStart(8,'0'));try{await navigator.clipboard.writeText(u.href);$('#copy').textContent='Copied!';setTimeout(()=>$('#copy').textContent='Copy vault link',1600)}catch{prompt('Vault link',u.href)}}
$('#sound').onclick=()=>{ac??=new AudioContext();muted=!muted;$('#sound').textContent=muted?'Sound off':'Sound on';tone(540)}
document.querySelectorAll('[data-k]').forEach(b=>b.onclick=()=>key(b.dataset.k))
let origin
canvas.onpointerdown=e=>{
 canvas.setPointerCapture(e.pointerId)
 let x=e.offsetX*1200/canvas.clientWidth,y=e.offsetY*760/canvas.clientHeight
 if(x>800&&y>655)return toggle()
 if(x>800&&y>=400&&y<580)return key('qer'[Math.floor((y-400)/60)])
 if(x<780&&mode==='play'){
 let target=nodes.findIndex(([a,b])=>Math.hypot(a-x,b-y)<20)
 if(target>=0){s.goal=target;s.queue=0}
 }
 origin=[e.clientX,e.clientY]
}
canvas.onpointerup=canvas.onpointercancel=()=>origin=null
canvas.onpointermove=e=>{
 if(!origin)return
 let x=e.clientX-origin[0],y=e.clientY-origin[1]
 if(Math.max(Math.abs(x),Math.abs(y))<16)return
 key(Math.abs(x)>Math.abs(y)?x>0?'d':'a':y>0?'s':'w');origin=[e.clientX,e.clientY]
}
slider.oninput=()=>{let f=frames[slider.value];$('output').textContent=f.t.toFixed(1)+' s';$('#events').textContent=f.log.slice(-3).map(a=>a.time.toFixed(1)+'s '+a.msg).join('  /  ');draw()}
$('#replay').onclick=()=>{slider.max=frames.length-1;slider.value=0;state('replay');slider.oninput()}
function loop(now){
 if(mode==='play'||mode==='demo'){
 carry+=Math.min(now-prev,200)
 while(carry>=25&&!s.end){
 carry-=25
 let score=s.score,hp=s.hp
 if(mode==='demo')pilot(s)
 step(s)
 if(hp!==s.hp)tone(100);else if(s.score>score)tone(s.score-score>=500?900:420)
 if(Math.round(s.t*40)%4===0||s.end)frames.push(structuredClone(s))
 }
 if(s.end){
 if(mode==='play'&&s.score>best){best=s.score;try{localStorage.spiralBest=best}catch{}}
 state('done')
 }
 draw()
 }
 prev=now;requestAnimationFrame(loop)
}
draw();requestAnimationFrame(loop)
