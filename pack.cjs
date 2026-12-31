const fs=require('fs')
let src=['routes','game','render','booth','ui','guide'].map(n=>fs.readFileSync(n+'.js','utf8'))
fs.writeFileSync('../Nocturne.html',fs.readFileSync('index.html','utf8').replace(/<script src=".*?"><\/script>/g,()=>'<script>'+src.shift()+'</script>'))
