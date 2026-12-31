const manual=$('#guideBox'),pages=[...manual.querySelectorAll('.lesson')],chapters=[...manual.querySelectorAll('nav button')]
let chapter=0,returnDelay=0
function illustrate(n){
 const picture=$('#example'),pen=picture.getContext('2d')
 const sample=fresh(4)
 let marks=[]
 if(n===0){
 sample.goal=sample.cores[1]
 marks=[[72,'1',aqua],[sample.goal,'2',brass],[80,'3',aqua]]
 }else if(n===1){
 sample.p=actor(70);sample.trail=[71,72];sample.goal=72
 marks=[[70,'A',aqua],[72,'B',ivory]]
 }else if(n===2){
 sample.t=5.6
 let k=sample.bridges[sample.band][0]
 marks=[[sample.band*16+k,'A',brass],[sample.band*16+(k+1)%16,'B',aqua]]
 }else if(n===3){
 sample.t=3;sample.ghost=actor(69);sample.link=5
 sample.routes=sample.bots.map(b=>path(sample,b.x,69,6))
 sample.forecast=sample.bots.map(b=>path(sample,b.x,40,6))
 marks=[[69,'Q','#d8c7ff'],[72,'YOU',aqua]]
 }else{
 while(!sample.end){pilot(sample);step(sample)}
 }
 paint(pen,sample,n===4?'done':'play',sample.t)
 for(let [i,text,color] of marks){
 const [x,y]=pos(i),a=x+(x>480?50:-50),b=y+(y<120?52:-48)
 pen.strokeStyle=color;pen.lineWidth=3;pen.beginPath();pen.moveTo(x,y);pen.lineTo(a,b);pen.stroke()
 pen.fillStyle='#04111c';pen.beginPath();pen.arc(a,b,31,0,Math.PI*2);pen.fill();pen.stroke()
 pen.fillStyle=color;pen.textAlign='center';pen.font='bold '+(text.length>1?21:34)+'px Segoe UI';pen.fillText(text,a,b+10)
 }
}
function lesson(i){
 chapter=i
 pages.forEach((el,j)=>{el.hidden=i!==j;chapters[j].setAttribute('aria-pressed',String(i===j))})
 $('#number').textContent='0'+(i+1)+' / 05'
 $('#previous').disabled=i===0
 $('#advance').textContent=i===4?'Back to vault →':'Next  →'
 $('#caption').textContent=pages[i].dataset.caption
 $('#example').setAttribute('aria-label',$('#caption').textContent)
 illustrate(i)
 $('#guideBody').scrollTop=0
}
chapters.forEach((b,i)=>b.onclick=()=>lesson(i))
$('#guide').onclick=()=>{
 if(active())toggle()
 returnDelay=expiry?Math.max(1000,expiry-Date.now()):0
 expiry=0
 manual.showModal();lesson(0)
}
manual.onclose=()=>{if(returnDelay&&mode!=='ready')expiry=Date.now()+returnDelay;returnDelay=0}
$('#close').onclick=()=>manual.close()
$('#previous').onclick=()=>lesson(Math.max(0,chapter-1))
$('#advance').onclick=()=>chapter===4?manual.close():lesson(chapter+1)
manual.onkeydown=e=>{
 if(e.key==='ArrowLeft'||e.key==='ArrowRight'){
 e.preventDefault();lesson(Math.max(0,Math.min(4,chapter+(e.key==='ArrowLeft'?-1:1))))
 }
}
