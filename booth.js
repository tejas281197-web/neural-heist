function localDay(now=new Date()){
 return [now.getFullYear(),now.getMonth()+1,now.getDate()].join('-')
}
function cleanBoard(data,day){
 if(data?.day!==day||!Number.isSafeInteger(data.count)||data.count<0||!Array.isArray(data.top))return {day,count:0,top:[]}
 let top=data.top.filter(v=>v&&Number.isSafeInteger(v.id)&&v.id>0&&Number.isInteger(v.points)&&v.points>=0&&Number.isFinite(v.seconds)&&v.seconds>=0&&v.seconds<=90&&Number.isInteger(v.prisms)&&v.prisms>=0&&v.prisms<=3)
 return {day,count:data.count,top:top.slice(0,10)}
}
function rankRun(board,s){
 let id=board.count+1
 let run={id,points:s.score,seconds:s.t,prisms:3-s.cores.length}
 let top=[...board.top,run].sort((a,b)=>b.points-a.points||a.id-b.id).slice(0,10)
 return {day:board.day,count:id,top}
}
function runStats(s){
 let first=s.flashes[0]?.t
 return ['First prism '+(first===undefined?'—':first.toFixed(1)+'s'),s.fooled+' echoes caught',3-s.hp+' hits',s.t.toFixed(1)+'s played'].join(' · ')
}
function playerState(id,booth,demo,retry,habits){
 return fresh(id,booth||demo||retry?undefined:habits)
}
function shouldRank(booth,mode,s){return booth&&mode==='play'&&Boolean(s.end)}
function resetDelay(booth,mode){
 if(!booth)return 0
 return mode==='done'?15000:['pause','replay'].includes(mode)?45000:0
}
