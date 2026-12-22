const src=require('fs').readFileSync('apk/assets/app.js','utf8');const a=src.indexOf('const MOVED'),b=src.indexOf('const N=');
const migrate=new Function(src.slice(a,b)+';return migrate')();
const c=src.indexOf('if(!(S.sv>=3)){'),e=src.indexOf('S.sv=3}',c)+7;
const remap=new Function('S',src.slice(c,e));
for(const x of JSON.parse(process.argv[2])){const d=migrate(x);remap(d);console.log(JSON.stringify([d.level,d.max]))}
