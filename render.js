const aqua='#78ffec',brass='#ffcf83',red='#ff665e',ivory='#fff3da',blue='#9eb7c7'
function point(a,t){
 let p=pos(a.from),q=pos(a.x),f=Math.max(0,Math.min(1,(t-a.at)/a.period))
 if(a.from!==a.x&&ring(a.from)===ring(a.x))return polar(105+ring(a.x)*58,a.from+f*(a.d===1?1:-1))
 return q.map((n,i)=>p[i]+(n-p[i])*f)
}
function paint(c,s,mode,time,hover=null){
 const t=s.t,pi=Math.PI,full=pi*2
 function stroke(points,color,width=1){
 c.beginPath();for(let [x,y] of points)c.lineTo(x,y)
 c.strokeStyle=color;c.lineWidth=width;c.stroke()
 }
 function disc(x,y,r,color){c.beginPath();c.arc(x,y,r,0,full);c.fillStyle=color;c.fill()}
 function halo(x,y,r,col){let g=c.createRadialGradient(x,y,0,x,y,r);g.addColorStop(0,col);g.addColorStop(1,col.slice(0,7)+'00');disc(x,y,r,g)}
 function arc(radius,col,width=1,start=0,len=16,depth=0){
 c.beginPath();c.ellipse(480,455+depth,radius,radius*.942,0,start*theta-pi/2,(start+len)*theta-pi/2);c.strokeStyle=col;c.lineWidth=width;c.stroke()
 }
 function label(str,x,y,size,col,font='Consolas'){c.font='600 '+size+'px '+font;c.fillStyle=col;c.textAlign='center';c.fillText(str,x,y)}
 function gem(x,y,r,col,angle=0){
 c.save();c.translate(x,y);c.rotate(angle);halo(0,0,r*2.6,col+'66')
 for(let j=0;j<4;j++){c.rotate(pi/2);c.fillStyle=[ivory,col,col+'88',col][j];c.beginPath();c.moveTo(0,-r);c.lineTo(r*.78,0);c.lineTo(0,0);c.fill()}
 c.restore()
 }
 function trace(a,color,w){
 for(let i=1;i<a.length;i++){
 let x=a[i-1],y=a[i]
 if(ring(x)===ring(y))arc(105+ring(x)*58,color,w,direction(x,y)===1?x:y,1)
 else stroke([pos(x),pos(y)],color,w)
 }}
 c.clearRect(0,0,960,910);c.lineCap='round'
 const metal=c.createLinearGradient(110,100,840,790)
 ;['#655138','#f8d794','#806649','#b08751','#54402f','#edc58b','#5b412a'].forEach((v,i)=>metal.addColorStop(i/6,v))
 halo(480,455,470,'#214e5c77')
 for(let i=0;i<135;i++){
 let [x,y]=polar(60+(i*73)%387,i*1.62+time*.012)
 disc(x,y,i%3===0?1.3:.7,'#ecd39c65')
 }
 arc(433,'#040b11',14,0,16,6);arc(434,metal,3);arc(441,'#a3885755')
 for(let j=0;j<192;j++)stroke([polar(j%12?416:409,j/12),polar(426,j/12)],j%12?'#987e525e':brass,j%12?1:2)
 for(let i=0;i<6;i++){
 let r=105+i*58,active=i===s.band
 let k=(s.rot[i]||0)-(s.spin?.r===i?s.spin.step*Math.pow(Math.max(0,1-(t-s.spin.at)/.65),3):0)
 arc(r,'#02070c',31,0,16,7);arc(r,'#263843',26,0,16,4);arc(r,'#091822',26)
 arc(r-13,metal,1.3);arc(r+13,metal,1.3)
 arc(r,active?'#806138':'#284550',18)
 arc(r,'#0d222e',14);arc(r,active?'#efba65':'#6797a0',2)
 for(let j=0;j<16;j++){
 arc(r-6,'#99bdc078',2,k+j+.13,.46)
 arc(r+6,'#91ada82e',2,k+j+.1,.8)
 }
 }
 for(let j=0;j<5;j++)for(let k of s.bridges[j]){
 let shift=s.spin?.r===j?s.spin.step*Math.pow(Math.max(0,1-(t-s.spin.at)/.65),3):0
 let a=polar(105+j*58,k-shift),b=polar(163+j*58,k-shift)
 stroke([a,b],'#050b10',21);stroke([a,b],j===s.band?brass:metal,17);stroke([a,b],'#122938',13);stroke([a,b],j===s.band?brass:'#89adb0',j===s.band?8:3)
 if(j===s.band){
 let v=polar(134+j*58,k-shift)
 disc(...v,6,brass);halo(...v,28,'#ffbe4070')
 if(s.shift-t<2){let n=polar(134+j*58,k+1);halo(...n,20,'#f9c26aaa');disc(...n,5,brass)}
 }
 }
 for(let i=0;i<96;i++){let p=pos(i);disc(...p,6,'#030e16');disc(...p,3.8,s.map.adj[i].length>2?'#d5d8bc':'#5c838a')}
 for(let i of s.dots){let [x,y]=pos(i);halo(x,y,15,'#39ffd68a');disc(x,y,5,aqua);disc(x,y,2,'#084646')}
 if(s.goal!==null){trace(path(s,s.p.x,s.goal),'#27d7c8aa',8);trace(path(s,s.p.x,s.goal),aqua,2)}
 if(hover!==null&&mode==='play'){c.setLineDash([5,6]);trace(path(s,s.p.x,hover),ivory,2);c.setLineDash([])}
 if(mode==='replay'||t<s.link){
 c.setLineDash([7,6]);s.routes.forEach((a,i)=>{if(i!==1||mode==='replay')trace(a,red,4)})
 if(t<s.link&&s.forecast[1])trace(s.forecast[1],'#c8a5ff',5)
 c.setLineDash([])
 }
 arc(78,metal,2);arc(68,'#344949',1);arc(74,aqua,3,0,16*(90-t)/90)
 disc(480,455,63,'#081620');halo(480,455,60,'#21546180')
 label(String(Math.ceil(90-t)).padStart(2,'0'),480,467,46,t>75?red:ivory,'Georgia')
 label('S E C',480,490,12,blue)
 let open=!s.cores.length
 c.fillStyle='#07141c';c.fillRect(441,65,78,34);label(open?'ESCAPE':'EXIT',480,88,18,open?aqua:brass)
 s.cores.forEach((i,j)=>{let [x,y]=pos(i);halo(x,y,42,'#fbaa3555');gem(x,y,19+2*Math.sin(time*3+j),brass)})
 for(let f of s.flashes){
 let age=t-f.t;if(age>1)continue
 let [x,y]=pos(f.x);c.globalAlpha=1-age
 for(let i=0;i<24;i++)disc(x+Math.cos(i*4)*age*(32+i*2),y+Math.sin(i*4)*age*(32+i*2),2,brass)
 c.globalAlpha=1
 }
 s.bots.forEach((b,i)=>{
 let [x,y]=point(b,t),col=t<b.stun?blue:red
 halo(x,y,36,col+'88');disc(x,y,15,'#2b0e1b')
 c.save();c.translate(x,y);c.rotate(time*(i===1?-1:1))
 for(let j=0;j<i+3;j++){c.rotate(full/(i+3));stroke([[-8,-14],[0,-19],[8,-13]],col,3)}
 c.restore();gem(x,y,9,col)
 })
 for(let [i,v] of s.trail.entries())disc(...pos(v),6-i,aqua+'60')
 for(let a of [s.p,s.ghost])if(a){
 let [x,y]=point(a,t),[u,v]=pos(a.from),col=a===s.p?aqua:'#d8c7ff'
 c.save();c.translate(x,y);c.rotate(x===u&&y===v?-pi/2:Math.atan2(y-v,x-u))
 if(a===s.p&&s.dark>t)c.globalAlpha=.55
 halo(0,0,44,col+'a0')
 if(a===s.p&&t<s.shield){c.strokeStyle=aqua;c.lineWidth=1.5;c.beginPath();c.arc(0,0,24,0,full);c.stroke()}
 for(let sign of [1,-1]){c.fillStyle=sign===1?col:ivory;c.beginPath();c.moveTo(22,0);c.lineTo(-15,13*sign);c.lineTo(-7,0);c.fill()}
 c.restore()
 }
 if(mode==='pause'||s.end&&mode!=='replay'){
 c.fillStyle='#04101bd9';c.fillRect(160,380,640,150)
 label(mode==='pause'?'Paused':s.end,480,455,49,ivory,'Georgia')
 label(mode==='pause'?'SPACE TO RESUME':s.score+' POINTS   /   '+s.fooled+' DECOYS CAUGHT',480,497,19,aqua)
 }
}
