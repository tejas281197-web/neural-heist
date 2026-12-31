function paint(c,s,mode,best=0){
 let t=s.t,home=mode==='ready',m=mode==='replay'
 function box(x,y,w,h,r,color,line){c.beginPath();c.roundRect(x,y,w,h,r);c.fillStyle=color;c.fill();if(line){c.lineWidth=1;c.strokeStyle=line;c.stroke()}}
 function txt(str,x,y,size,color=white,bold=600,align='left',font='Segoe UI'){c.fillStyle=color;c.font=bold+' '+size+'px "'+font+'", sans-serif';c.textAlign=align;c.fillText(str,x,y)}
 function dot(x,y,r,color,glow=0){c.shadowColor=color;c.shadowBlur=glow;c.fillStyle=color;c.beginPath();c.arc(x,y,r,0,Math.PI*2);c.fill();c.shadowBlur=0}
 function line(path,col,w){c.beginPath();for(let v of path)c.lineTo(...pos(v));c.strokeStyle=col;c.lineWidth=w;c.stroke()}
 let bg=c.createLinearGradient(0,0,1200,760);bg.addColorStop(0,'#0c1b36');bg.addColorStop(.6,'#080d20');bg.addColorStop(1,'#17102b')
 box(0,0,1200,760,0,bg)
 for(let j=0;j<3;j++){c.save();c.translate(44+j*11,42);c.rotate(.5);box(-4,-13,7,26,2,j===2?purple:cyan);c.restore()}
 txt('NEURAL',90,53,31);txt('HEIST',226,53,31,cyan)
 txt('N E X U S    /    0 1',705,48,14,grey,700,'right')
 txt('SCORE   '+String(s.score).padStart(5,'0'),780,49,19)
 txt('BEST   '+String(best).padStart(5,'0'),1155,49,18,grey,600,'right')
 box(37,83,734,642,30,'#050c1c','#294161')
 c.lineCap='round';c.lineJoin='round'
 for(let [w,col] of [[42,'#163d68'],[39,'#112447'],[32,'#091327']]){
 edges.forEach((e,i)=>{for(let d of e)if(d>0)line([i,i+d],col,w)})
 }
 for(let v of s.dots)dot(...pos(v),2.6,'#84b9dc')
 let open=!s.cores.length
 box(712,664,28,32,6,open?'#095d47':'#2b3452',open?cyan:grey)
 txt(open?'↗':'×',726,688,22,open?cyan:grey,800,'center')
 for(let v of s.cores){
 let [x,y]=pos(v);c.save();c.translate(x,y);c.rotate(Math.PI/4)
 c.shadowColor=gold;c.shadowBlur=16;box(-10,-10,20,20,3,'#a46627',gold);box(-6,-6,12,12,2,gold);c.restore()
 }
 if(t<s.link||m){c.setLineDash([5,7]);s.routes.forEach((r,i)=>line(r,[pink,purple,gold][i],3));c.setLineDash([])}
 s.bots.forEach((b,i)=>{
 let [x,y]=point(b,t);c.save();c.translate(x,y);c.shadowBlur=16;c.shadowColor=pink
 c.beginPath();for(let j=0;j<6;j++)c.lineTo(15*Math.sin(j*Math.PI/3),15*Math.cos(j*Math.PI/3));c.closePath();c.fillStyle=pink;c.fill();c.shadowBlur=0
 box(-10,-5,20,10,5,'#370e31');dot(i-1,0,3,[white,purple,gold][i]);c.restore()
 })
 s.trail.forEach((v,i)=>dot(...pos(v),6-i,cyan+'55'))
 for(let a of [s.ghost,s.p])if(a){
 let [x,y]=point(a,t),col=a===s.p?cyan:white
 if(t<s.dark&&a===s.p)c.globalAlpha=.45
 dot(x,y,13,col,22);dot(x,y,7,'#085069');dot(x,y,4,white)
 if(t<s.shield||home){c.strokeStyle=col;c.lineWidth=1.5;c.beginPath();c.arc(x,y,19+Math.sin(6*t),0,Math.PI*2);c.stroke()}
 c.globalAlpha=1
 }
 let x=804
 txt(home?'MISSION   /   01':m?'REPLAY   /   NEXUS':mode==='demo'?'AUTO   /   DEMO':'LIVE   /   NEXUS',x,118,15,cyan)
 txt(home?'Outsmart NEXUS':s.end||(!open?'Steal the cores':'Reach the exit'),x,165,37)
 txt(home?'Grab 3 gold cores. Escape bottom right.':open?'Head to the green gate. Avoid red hunters.':'Collect gold diamonds. Avoid red hunters.',x,196,17,grey,500)
 box(x,220,354,100,16,'#121e36','#23385b')
 ;['TIME','CORES','SHIELDS'].forEach((v,i)=>txt(v,x+19+i*113,250,14,grey))
 txt(Math.ceil(90-t)+'s',x+19,296,32,t>75?pink:white);txt((3-s.cores.length)+'/3',x+132,296,32,gold)
 for(let i=0;i<3;i++)box(x+245+i*23,273,17,22,5,i<s.hp?cyan:'#34435a')
 txt('ENERGY',x,357,15,grey);txt(s.energy+' / 100',1156,357,15,cyan,700,'right')
 box(x,372,354,7,4,'#263650');if(s.energy)box(x,372,s.energy*3.54,7,4,cyan)
 ;['Decoy','Blackout','Mind Link'].forEach((label,i)=>{
 let y=401+i*60,cost=[25,35,15][i],ready=s.cd[i]<=t&&cost<=s.energy
 box(x,y,354,51,10,ready?'#162541':'#11182a','#253958');box(x+10,y+10,32,31,7,'#263c5e')
 txt(['Q','E','R'][i],x+26,y+32,18,white,700,'center');txt(label,x+55,y+32,19,ready?white:grey)
 txt(s.cd[i]>t?Math.ceil(s.cd[i]-t)+'s':[ 'Lure','Hide','Predict'][i]+'  ·  '+cost,1143,y+31,16,ready?cyan:grey,600,'right')
 })
 txt('NEXUS   /   DECISION LOG',x,615,14,purple)
 txt(s.log.at(-1)?.msg||'Your turns train the hunters.',x,644,17,white,500)
 box(x,668,354,56,13,home||s.end?cyan:'#192b47')
 txt(home?'Start heist   →':m?'Scrub replay below':s.end?'Play again   →':mode==='pause'?'Resume':'Pause   /   Space',981,704,20,home||s.end?'#041826':white,700,'center')
}
