const fs=require('fs')
let src=['routes','game','render','ui'].map(n=>fs.readFileSync(n+'.js','utf8'))
fs.writeFileSync('../Neural-Heist.html',fs.readFileSync('index.html','utf8').replace(/<script src=".*?"><\/script>/g,()=>'<script>'+src.shift()+'</script>'))
