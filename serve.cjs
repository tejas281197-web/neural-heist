const http=require('node:http'),fs=require('node:fs')
const port=Number(process.argv[2]||4314)
const scripts=['routes','game','render','booth','ui','guide'].map(n=>n+'.js')
const files=new Map(['index.html',...scripts].map(f=>['/'+f,fs.readFileSync(__dirname+'/'+f)]))
http.createServer((req,res)=>{
 let page=req.url.split('?')[0]
 if(page==='/')page='/index.html'
 if(!files.has(page)){res.writeHead(404);return res.end()}
 res.writeHead(200,{'Content-Type':(page.endsWith('.js')?'text/javascript':'text/html')+'; charset=utf-8','Cache-Control':'no-store'})
 res.end(files.get(page))
}).listen(port,'127.0.0.1',()=>console.log('Open http://127.0.0.1:'+port+'/'))
