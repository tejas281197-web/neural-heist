const $=q=>document.querySelector(q),canvas=$('canvas'),ctx=canvas.getContext('2d'),slider=$('input'),buttons=[...document.querySelectorAll('#tools button')]
const random=()=>crypto.getRandomValues(new Uint32Array(1))[0]
let seed=new URLSearchParams(location.search).get('vault'),mode='ready',s=fresh(/^[0-9a-f]{8}$/i.test(seed)?parseInt(seed,16):random()),historyFrames=[],hover=null,last=0,carry=0,prior,best=0,memory,ac,sound=false
try{best=Number(localStorage.nocturneBest)||0;let m=JSON.parse(localStorage.nocturneHabits);if(Array.isArray(m)&&m.length===4&&m.every(x=>x>0&&x<25))memory=m}catch{}
let booth=true,expiry=0,results='',screenTab,ephemeral=false
const audience=location.hash==='#scores',boardKey='nocturneDaily2'
function readBoard(){
 try{return cleanBoard(JSON.parse(localStorage.getItem(boardKey)),localDay())}catch{return cleanBoard(null,localDay())}
}
let board=readBoard()
function boardView(){
 if(board.day!==localDay())board=cleanBoard(null,localDay())
 $('#total').textContent=board.count+(board.count===1?' booth run · ':' booth runs · ')+new Date().toLocaleDateString()+' · resets at midnight'
 $('#ranking').replaceChildren()
 board.top.forEach((v,i)=>{
 let row=document.createElement('li')
 for(let [tag,str] of [['b','#'+(i+1)+'   Player '+v.id],['span',v.prisms+' / 3 prisms'],['b',v.points+' pts']]){
 let el=document.createElement(tag);el.textContent=str;row.append(el)
 }
 $('#ranking').append(row)
 })
 if(!board.count)$('#ranking').textContent='Finish a booth heist to set the first score.'
 $('#storageNote').textContent=ephemeral?'Session only · local storage unavailable':'Same browser · no Wi-Fi needed'
}
function record(){
 board=rankRun(cleanBoard(board,localDay()),s)
 try{localStorage.setItem(boardKey,JSON.stringify(board))}catch{ephemeral=true}
 results='Player '+board.count+' · '+runStats(s)
 if(screenTab&&!screenTab.closed)screenTab.postMessage(board,location.protocol==='file:'?'*':location.origin)
}
function resetBooth(){
 document.querySelectorAll('dialog[open]').forEach(el=>el.close())
 s=fresh(random());historyFrames=[];results='';hover=null;prior=null;carry=0
 slider.value=0;$('#events').textContent='';$('#forget').textContent='Clear learned habits'
 change('ready')
}
$('#mode').onclick=()=>{if(active()||mode==='pause')return;booth=!booth;resetBooth()}
$('#scores').onclick=()=>{if(active())toggle();boardView();$('#board').showModal()}
$('#back').onclick=()=>$('#board').close()
$('#wall').onclick=()=>{
 screenTab=window.open(location.href.split('#')[0]+'#scores','nocturneScores')
 if(!screenTab)$('#storageNote').textContent='Allow this local window to open the scoreboard.'
}
addEventListener('storage',e=>{if(e.key===boardKey){board=readBoard();boardView()}})
addEventListener('message',e=>{
 if(e.origin!==location.origin)return
 if(audience&&e.source===opener){board=cleanBoard(e.data,localDay());boardView()}
 else if(screenTab&&e.source===screenTab&&e.data==='ready')screenTab.postMessage(board,location.protocol==='file:'?'*':location.origin)
})
setInterval(()=>{if(board.day!==localDay())boardView()},1000)
function tone(n){
 if(!sound)return
 let o=ac.createOscillator(),g=ac.createGain();o.frequency.value=n;o.frequency.exponentialRampToValueAtTime(n*.55,ac.currentTime+.18);g.gain.value=.055;g.gain.exponentialRampToValueAtTime(.0001,ac.currentTime+.22);o.connect(g).connect(ac.destination);o.start();o.stop(ac.currentTime+.22)
}
function save(){let {map,...rest}=s;historyFrames.push({...structuredClone(rest),map})}
const active=()=>mode==='play'||mode==='demo'
const movementKeys=['ArrowUp','ArrowRight','ArrowDown','ArrowLeft','w','d','s','a']
function change(v){
 s.queue=-1
 mode=v;hover=null;let delay=resetDelay(booth,v);expiry=delay?Date.now()+delay:0
 $('#mode').textContent=booth?'Booth ▾':'Adaptive ▾';$('#mode').disabled=active()||v==='pause'
 $('#analysis').textContent=s.end?results:''
 $('#seed').disabled=active()||v==='pause'
 document.body.classList.toggle('active',active()||mode==='pause')
 $('#primary').textContent=({ready:'Start heist',pause:'Resume',done:'Play again',replay:'Play again'})[mode]||'Pause'
 $('#demo').hidden=active()||mode==='pause'||!!s.end
 $('#new').hidden=active()
 $('#retry').hidden=$('#replay').hidden=!s.end
 $('#review').hidden=v!=='replay'
 $('#seed').textContent='VAULT '+s.seed.toString(16).padStart(8,'0').toUpperCase()
 $('#best').textContent='BEST '+best
 $('#intro').textContent=active()?'Tap gold prisms, then EXIT. Avoid red hunters. Gold bridges move next.':s.end?'Review the hunt or try this vault again.':'Steal three gold prisms. Escape at twelve o’clock. Tap a destination to steer your ship as the bridges turn.'
}
function start(v='play',id=s.seed,retry=false){
 results='';s=playerState(id,booth,v==='demo',retry,memory);historyFrames=[];save();carry=0;change(v);tone(600)
}
function toggle(){if(active()){prior=mode;change('pause')}else if(mode==='pause')change(prior);else start('play',s.seed,!!s.end)}
$('#primary').onclick=toggle
$('#demo').onclick=()=>start('demo',1)
$('#retry').onclick=()=>start('play',s.seed,true)
$('#new').onclick=resetBooth
$('#sound').onclick=()=>{ac??=new AudioContext();sound=!sound;$('#sound').textContent=sound?'Sound on':'Sound off';tone(800)}
$('#forget').onclick=()=>{memory=undefined;try{localStorage.removeItem('nocturneHabits')}catch{}$('#forget').textContent='Saved habits cleared'}
$('#seed').onclick=()=>{if(active()||mode==='pause')return;let v=prompt('Enter an eight-character vault code');if(/^[0-9a-f]{8}$/i.test(v)){s=fresh(parseInt(v,16));change('ready')}}
$('#share').onclick=async()=>{let u=new URL(location.href);u.searchParams.set('vault',s.seed.toString(16).padStart(8,'0'));let code=location.protocol==='file:'?u.searchParams.get('vault'):u.href;try{await navigator.clipboard.writeText(code);$('#share').textContent='Copied';setTimeout(()=>$('#share').textContent='Copy vault code',1600)}catch{prompt('Vault code',code)}}
$('#replay').onclick=()=>{slider.max=historyFrames.length-1;slider.value=0;change('replay');slider.oninput()}
slider.oninput=()=>{if(booth)expiry=Date.now()+45000;let f=historyFrames[slider.value];$('#events').textContent=f.t.toFixed(1)+'s  '+f.log.slice(-2).map(x=>x.msg).join(' / ')}
function cast(i){if(mode==='play'&&power(s,i))tone(350+i*160)}
buttons.forEach((b,i)=>b.onclick=()=>cast(i))
onblur=()=>{if(active())toggle()}
onkeydown=e=>{
 if(audience||$('dialog[open]')||e.target===slider||e.altKey||e.ctrlKey||e.metaKey)return
 if(e.key==='Enter'&&e.target.closest('button'))return
 if(e.key.startsWith('Arrow')||e.key===' ')e.preventDefault()
 if(e.repeat)return
 if(e.key===' '||e.key==='Enter')return toggle()
 if(mode!=='play')return
 let k=e.key.length===1?e.key.toLowerCase():e.key
 let i=movementKeys.indexOf(k)
 if(k==='x')return reverseShip(s)
 if(i>=0)steer(s,i%4)
 if('qerf'.includes(k))cast('qerf'.indexOf(k))
}
function locate(e){
 let b=canvas.getBoundingClientRect(),scale=Math.min(b.width/960,b.height/910),x=(e.clientX-b.left-b.width/2)/scale+480,y=(e.clientY-b.top-b.height/2)/scale+455
 let nearest=null,d=34
 hoops.forEach((_,i)=>{let [a,b]=pos(i),v=Math.hypot(a-x,b-y);if(v<d){nearest=i;d=v}})
 return nearest
}
canvas.onpointermove=e=>hover=locate(e)
canvas.onpointerleave=()=>hover=null
canvas.onpointerdown=e=>{let v=locate(e);if(v===null)return;if(mode==='ready')start();if(mode==='play'){s.drive=-1;s.goal=v;s.queue=-1;hover=null;tone(440)}}
function update(f){
 function show(q,v){let n=$(q);if(n.textContent!==v)n.textContent=v}
 show('#reset',expiry?'Booth reset in '+Math.max(0,Math.ceil((expiry-Date.now())/1000))+'s':'')
 show('#best',booth?'TODAY '+(board.day===localDay()?board.top[0]?.points??0:0):'BEST '+best)
 show('#cores',3-f.cores.length+' / 3');show('#hp','◆'.repeat(f.hp)+'◇'.repeat(3-f.hp));show('#score',String(f.score).padStart(4,'0'))
 show('#energy',f.energy+' / 100');$('#bar').style.width=f.energy+'%'
 show('#shift','RING 0'+(f.band+1)+'  ·  '+Math.ceil(f.shift-f.t)+'s')
 show('#status',({demo:'AI PILOT',pause:'PAUSED',replay:'TRUE ROUTES',done:f.end})[mode]||(f.dark>f.t?'VEILED':f.link>f.t?'SCAN ACTIVE':'BRIDGE SHIFT'))
 show('#report',f.end||f.log.at(-1)?.msg||'Scan the Oracle. It may bluff.')
 buttons.forEach((b,i)=>{let cost=[20,30,15,20][i],wait=Math.ceil(f.cd[i]-f.t);b.disabled=mode!=='play'||wait>0||f.energy<cost;show('#tools button:nth-child('+(i+1)+') em',wait>0?wait+'s':String(cost))})
}
function loop(now){
 if(expiry&&Date.now()>=expiry)resetBooth()
 if(active()){
 carry+=Math.min(now-last,250)
 while(carry>=25&&!s.end){
 carry-=25;let hp=s.hp,score=s.score
 if(mode==='demo')pilot(s)
 step(s)
 if(hp!==s.hp)tone(120);else if(s.score>score)tone(s.score-score>=500?980:590)
 if(Math.round(s.t*40)%4===0||s.end)save()
 }
 if(s.end){
 results=(mode==='demo'?'AI demo · ':'')+runStats(s)
 if(shouldRank(booth,mode,s))record()
 if(mode==='play'&&!booth){
 best=Math.max(best,s.score);memory=s.counts.map(v=>Math.min(20,1+Math.floor(v*.55)))
 try{localStorage.nocturneBest=best;localStorage.nocturneHabits=JSON.stringify(memory)}catch{}
 }
 change('done')
 }
 }
 let f=mode==='replay'?historyFrames[slider.value]:s
 update(f);paint(ctx,f,mode,mode==='ready'?now/1000:f.t,hover)
 last=now;requestAnimationFrame(loop)
}
if(audience){
 document.body.classList.add('audience');$('#board').show();boardView()
 if(opener)opener.postMessage('ready',location.protocol==='file:'?'*':location.origin)
}else{change('ready');requestAnimationFrame(loop)}
