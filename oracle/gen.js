const tafqit=new Function(require('fs').readFileSync('./tafqit/tafqit.js','utf8')+';return tafqit;')();
function rng(a){return function(){a|=0;a=a+0x6D2B79F5|0;let t=Math.imul(a^a>>>15,1|a);t=t+Math.imul(t^t>>>7,61|t)^t;return((t^t>>>14)>>>0)/4294967296}}
const r=rng(20261210);
const nums=new Set();
for(let i=0;i<=40;i++)nums.add(String(i));
[100,101,102,103,110,111,112,199,200,201,202,203,211,212,222,300,999,1000,1001,1002,1003,2000,2001,2002,2003,2012,3000,10000,11000,12000,20000,21000,100000,101000,102000,200000,201000,202000,300000,1000000,1000001,1000002,2000000,2000001,2000002,11000000,12000000,111111,222222,1000000000,2000000000,1000000000000].forEach(x=>nums.add(String(x)));
while(nums.size<700){const d=1+Math.floor(r()*13);let s='';for(let i=0;i<d;i++)s+=Math.floor(r()*10);s=s.replace(/^0+/,'')||'0';nums.add(s)}
const out=[];
const subj={M:["دينار","ديناران","دنانير","دينارًا"],F:["هللة","هللتان","هللات","هللة"]};
const norm=t=>t.replace(/ً/g,'').replace(/مائ/g,'مئ').replace(/ترليون/g,'تريليون').replace(/كوادرليون/g,'كوادريليون');
for(const n of nums){
  for(const fem of [0,1]) for(const ag of [0,1]){
    const o={}; if(fem)o.Feminine="on"; if(ag)o.AG="on";
    out.push(['P',n,fem,ag,norm(tafqit(n,o))].join('\t'));
  }
  for(const k of ['M','F']){
    const o={Subject:subj[k]}; if(k==='F')o.Feminine="on";
    out.push(['S'+k,n,k==='F'?1:0,0,norm(tafqit(n,o))].join('\t'));
  }
}
require('fs').writeFileSync(process.argv[2],out.join('\n'));
console.log(out.length);
