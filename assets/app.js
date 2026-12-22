'use strict';
const START='2026-12-17', CYCLE=['push','pull','legs','push','pull','court','rest'],FOCI=['push','pull','legs','rest','court','core'];
// Work that follows the main sets of a day, in order.
const EXTRAS={legs:['hams','calf','iso'],pull:['rear'],court:['core']},PRE={legs:['plyo']},extraSets=x=>x==='hams'?5:x==='plyo'?6:x==='core'?4:x==='calf'?4:x==='rear'?3:2;
const ISO=[['Wall sit','45 s'],['Split squat hold','30 s each leg']];
const PLYO=[['Jump squat','8 reps'],['Jumping lunge','6 reps/leg'],['Tuck jump','5 reps']];
const WORD={plyo:'Jumps',push:'Push-ups',pike:'Pikes',pull:'Pull-ups',legs:'Squats',base:'Push-ups',hams:'Hams',calf:'Calves',rear:'Rear delts',iso:'Holds',rdl:'RDL',core:'Core'};
const P={
 push:{n:'Push',c:'#4DA3FF',s:'▲',t:10,l:[['Wall push-up',25],['High incline push-up',20],['Knee push-up',20],['Low incline push-up',15],['Push-up',20],['Diamond push-up',15],['Decline push-up',15],['High decline push-up',15],['Pseudo planche push-up',12],['Archer push-up',10],['Incline one-arm push-up',10],['One-arm negative',5],['One-arm push-up',10]]},
 pull:{n:'Pull',c:'#FF6B6B',s:'▼',t:8,l:[['Active hang',30,1],['Scapular pull',12],['Jumping pull-up',10],['Negative pull-up',5],['Chin-up',8],['Pull-up',10],['L-sit pull-up',8],['Chest-to-bar',8],['Archer pull-up',6],['One-arm negative',3],['Assisted one-arm pull-up',5],['One-arm pull-up',5]]},
 legs:{n:'Legs',c:'#4ADE80',s:'■',t:8,l:[['Squat',25],['Pause squat',20],['Split squat',20],['Bulgarian squat',15],['Step-down',12],['Box pistol',10],['Assisted pistol',10],['Shrimp squat',10],['Pistol squat',10],['Weighted pistol',12]]},
 rest:{n:'Rest',c:'#9E9E9E',s:'▬',t:0,note:'Recovery is when you build. An easy 20-30 min walk or cycle is welcome: log it below',l:[]},
 court:{n:'Badminton',c:'#FFC247',s:'●',t:1,note:'Shadows or a game, 30-45 min',l:[]},
 core:{n:'Core',c:'#C084FC',s:'◆',t:4,note:'Planks and hollow holds',l:[]}};
const HAMS={l:[['Glute bridge',25],['Single-leg bridge',15],['Bridge walkout',10],['Towel curl, lowering',8],['Towel slide curl',12],['One-leg curl, lowering',6],['One-leg slide curl',10]]};
const CALF=[['Calf raise',25],['Single-leg calf raise',20],['Single-leg calf raise, 3 s lowering',15],['Single-leg calf raise off a step',15]];
const REAR=[['Prone T raise',20],['Prone Y raise',20],['Prone Y-T-W',15],['Prone Y-T-W, 3 s hold',10]];
const CORE=[['Front plank','30-45 s hold'],['Side plank','30 s each side'],['Hollow hold','20-30 s hold']];
const PIKE=[['Pike push-up',15],['Feet-elevated pike push-up',12],['Wall handstand negative',8],['Partial handstand push-up',8],['Wall handstand push-up',5]];
const pikeOpen=()=>(S.level.push||0)>=4;
const ladder=key=>key==='pike'?PIKE:key==='calf'?CALF:key==='rear'?REAR:key==='hams'?HAMS.l:key==='rdl'||key==='plyo'||key==='iso'?[]:P[key].l;
const CORNERS=['Front left','Front right','Mid left','Mid right','Rear left','Rear right'];
const KEY='tracker.v1';
let S={lv:3,log:[],level:{push:2,pull:0,legs:0},max:{push:{2:10},pull:{0:30},legs:{0:20}},weigh:[],goal:null,pick:null,rest:90};
// Where each step of the first, shorter ladders sits in the longer ones.
const MOVED={push:[1,2,4,6,5,9],pull:[0,2,4,6,8,9],legs:[0,2,3,6,8]};
const THIRD={push:[0,1,2,3,4,5,6,7,8,9,11],pull:[0,1,2,3,5,6,7,8,9,10,11],legs:[0,1,2,3,4,5,6,7,8]};
function migrate(d){if(!d||d.lv>=3)return d;for(const f in MOVED){const step=l=>{if(!(d.lv>=2))l=MOVED[f][l]??l;return THIRD[f][l]??l};
 if(d.level)d.level[f]=step(d.level[f]||0);const m=d.max&&d.max[f];if(m)d.max[f]=Object.fromEntries(Object.entries(m).map(([l,v])=>[step(+l),v]))}
 delete d.score;delete d.base;delete d.rep;d.lv=3;return d}
const N=window.Android;
function fill(){S.level.hams??=0;S.max.hams??={0:15};S.level.calf??=0;S.max.calf??={0:20};S.level.rear??=0;S.max.rear??={0:15};S.level.pike??=0;S.max.pike??={0:5};if(!(S.sv>=2)){delete S.base;delete S.score;S.sv=2}
 if(!(S.sv>=3)){const m=l=>l<2?0:l===2?1:l===3?1:l-2;S.level.pull=m(S.level.pull||0);const o=S.max.pull||{},n={};for(const l of Object.keys(o).map(Number).sort((a,b)=>a-b))n[m(l)]=o[l];S.max.pull=n;S.sv=3}S.walk??=[];S.jump??=[]}
function load(){try{Object.assign(S,migrate(JSON.parse(N?N.load():localStorage.getItem(KEY)))||{})}catch(e){}fill()}
load();
const save=()=>{const j=JSON.stringify(S);if(N)N.save(j);else localStorage.setItem(KEY,j)};
function reload(){load();baseline();render()}
const ymd=d=>d.getFullYear()+'-'+String(d.getMonth()+1).padStart(2,'0')+'-'+String(d.getDate()).padStart(2,'0');
const today=()=>ymd(new Date());
const back=(k,n)=>new Date(Date.parse(k)-n*864e5).toISOString().slice(0,10);
const gap=(a,b)=>Math.round((Date.parse(b)-Date.parse(a))/864e5);
const entry=d=>S.log.find(e=>e.d===d);
const at=(p,f)=>{for(let n=0;n<7;n++)if(CYCLE[(p+n)%7]===f)return(p+n)%7;return(p+6)%7};
// Each logged day moves the plan past the next slot with that focus.
function slot(k){const past=S.log.filter(e=>e.d<k).sort((a,b)=>a.d<b.d?-1:1);if(!past.length)return 0;let p=0;for(const e of past)p=(at(p,e.f)+1)%7;
 for(let g=gap(past[past.length-1].d,k)-1;g>0&&CYCLE[p]==='rest';g--)p=(p+1)%7;return p}
const planned=k=>CYCLE[slot(k)];
const isDeload=d=>{const g=gap(START,d);return g>=0&&(Math.floor(g/7)+1)%6===0};
const goalOf=(n,d)=>isDeload(d)&&n>1?Math.ceil(n/2):n;
// One day as ordered blocks of sets: [key, sets]. Jumps first, then the main lift (pikes take its last sets), then add-ons.
const blocks=(id,k)=>{const main=goalOf(mainSets(id),k),g4=goalOf(4,k),b=(PRE[id]||[]).map(x=>[x,goalOf(extraSets(x),k)]);
 const dia=id==='push'&&(S.level.push||0)===5,base=goalOf(4,k),p3=goalOf(3,k);
 // Diamond leans on the triceps, so part of the day goes back to plain push-ups for the chest, and pikes cover the shoulders.
 if(dia&&main-base-p3>=1)b.push(['push',main-base-p3],['base',base],['pike',p3]);
 else if(id==='push'&&pikeOpen()&&main>g4)b.push(['push',main-g4],['pike',g4]);else b.push([id,main]);
 return b.concat((EXTRAS[id]||[]).map(x=>[x,goalOf(extraSets(x),k)]))};
const MAIN={push:12,pull:10,legs:6,court:1,core:4};
// Fewer sets where each set is long (hangs, wall push-ups, first squat), more where it is only a few hard reps.
const mainSets=f=>{const n=MAIN[f]||0,l=P[f]&&P[f].l?ladder(f):[];if(!l.length)return n;const g=l[Math.min(l.length-1,S.level[f]||0)][1];return g>=25?n-(f==='legs'?0:1):g<=6?n+2:n};
const total=(f,d)=>blocks(f,d).reduce((n,b)=>n+b[1],0);
const jumpDue=k=>!S.jump.some(j=>gap(j.d,k)>=0&&gap(j.d,k)<14);
function info(){const k=today(),done=entry(k),due=planned(k),id=done?done.f:(S.pick&&S.pick.d===k?S.pick.f:due),p=P[id],sets=done?done.s:0,main=goalOf(mainSets(id),k),goal=total(id,k);
 const bl=blocks(id,k),pre=(PRE[id]||[]).reduce((n,x)=>n+goalOf(extraSets(x),k),0);let key=bl[bl.length-1][0],ix=0,at=0;const plan=[];
 let burst=0;
 for(const[x,n]of bl){if(sets<at+n){if(!plan.length){key=x;ix=sets-at;if(n>1&&ix===n-1&&ladder(x==='base'?'push':x).length&&!isDeload(k))burst=1}plan.push([x,at+n-Math.max(sets,at)])}at+=n}
 // Past the plan, extra sets are burst sets on the day's main lift.
 if(goal&&sets>=goal&&ladder(id).length&&!isDeload(k)){key=id;ix=0;burst=2}
 const lk=key==='base'?'push':key,lv=key==='base'?Math.max(0,(S.level.push||0)-1):S.level[key]||0,step=ladder(lk)[lv],max=(S.max[lk]||{})[lv]||5,hang=!!(step&&step[2]);
 const move=step?step[0]:key==='plyo'?PLYO[ix%3][0]:key==='iso'?ISO[ix%2][0]:key==='court'?'Shadows or a game':key==='core'?CORE[ix%3][0]:key==='rdl'?'Single-leg deadlift':'Recover';
 return{k,done,due,id,p,key,move,lv,step,max,hang,target:hang?Math.max(5,max-5):Math.max(1,max-2),burst,sets,main,goal,pre,plan,ix}}
const curRep=i=>S.rep&&S.rep.d===i.k&&S.rep.f===i.key&&(S.rep.b||0)===i.burst?S.rep.n:null,shown=i=>curRep(i)??(i.burst?i.max:i.target);
// Points over the last seven days. They reward turning up; Strength ignores them.
function points(){const k=today(),recent=d=>gap(d,k)>=0&&gap(d,k)<7;let sum=0;
 for(const e of S.log)if(recent(e.d)){const core=e.f==='core'?e.s:e.f==='court'?Math.max(0,e.s-(e.m??1)):0;sum+=10*e.s+5*core+(e.b||[]).reduce((a,v)=>a+v,0)+(e.s>0&&e.s>=(e.g??total(e.f,e.d))?20:0)}
 for(const w of S.walk)if(recent(w.d))sum+=Math.min(50,Math.round(10*w.km));return sum}
let tab='today',timer=null,left=0,drill=null,lock=null;
const rung=f=>{if(f==='pike'&&!pikeOpen())return 0;const l=S.level[f]||0;return(l+Math.min(1,((S.max[f]||{})[l]||5)/ladder(f)[l][1]))/ladder(f).length*100};
const SUBS={push:['push','pike'],pull:['pull'],legs:['legs','hams']},share=f=>f==='push'?.6:f==='pike'?.4:f==='legs'||f==='hams'?.5:1;
const part=f=>SUBS[f].reduce((n,x)=>n+share(x)*rung(x),0);
const strength=()=>Math.round((part('push')+part('pull')+part('legs'))/3);
function milestone(){const sum=part('push')+part('pull')+part('legs'),now=Math.round(sum/3),need=(now+.5)*3-sum;let best=null,least=1e9;
 for(const f of ['push','pike','pull','legs','hams']){if(f==='pike'&&!pikeOpen())continue;const l=S.level[f]||0,max=(S.max[f]||{})[l]||5,[,gate,hold]=ladder(f)[l];
  const more=Math.max(1,Math.ceil(need/(share(f)*100/ladder(f).length/gate)-1e-9));
  if(max+more<=gate&&more<least){least=more;best=more+' '+(f==='hams'?'hamstring':f)+(hold?' s':more===1?' rep':' reps')+' to '+(now+1)}}
 return best||'Move up a step to gain points'}
// Sessions done against four a week over the last 28 days, or -1 before there is anything to judge.
function consistency(){const k=today();let days=gap(START,k)+(entry(k)?1:0);if(days<1)return-1;days=Math.min(28,days);let done=0;
 for(const e of S.log){const ago=gap(e.d,k),w=gap(START,e.d);if(ago<0||ago>=28||w<0||e.f==='rest'||e.f==='core')continue;
  done+=Math.min(1,e.s/(e.f==='court'?(e.m??1):(e.g??total(e.f,e.d))))}
 return Math.min(100,Math.round(done/Math.max(1,days*6/7)*100))}
function ensure(i){let e=entry(i.k);if(!e){e={d:i.k,f:i.id,s:0,r:[],plyo:0};S.log.push(e)}return e}
const baseline=()=>{if(S.base==null)S.base=strength()};
function record(){const d=today();S.score=(S.score||[]).filter(x=>x.d!==d).concat({d,v:strength()}).slice(-60)}
const maxOf=key=>(S.max[key]||{})[S.level[key]||0]||5,holds=key=>!!(ladder(key)[S.level[key]||0]||[])[2];
function setMax(key,v){(S.max[key]=S.max[key]||{})[S.level[key]||0]=Math.max(1,v);(S.tested=S.tested||{})[key]=today();record()}
const weekColors=()=>Array.from({length:7},(_,n)=>{const e=entry(back(today(),6-n));return e?P[e.f].c:null});
function beep(f,ms){try{const a=beep.a||(beep.a=new AudioContext());a.resume();const o=a.createOscillator();o.frequency.value=f;o.connect(a.destination);o.start();o.stop(a.currentTime+ms/1000)}catch(e){}}
const awake=async on=>{if(N)return N.awake(on);try{if(on)lock=await navigator.wakeLock.request('screen');else if(lock){await lock.release();lock=null}}catch(e){}};
function startRest(){clearInterval(timer);const end=Date.now()+S.rest*1000;left=S.rest;awake(true);
 timer=setInterval(()=>{left=Math.max(0,Math.ceil((end-Date.now())/1000));const el=document.getElementById('rest');if(el)el.textContent='Rest '+left+' s';
  if(!left){clearInterval(timer);awake(false);beep(880,400);navigator.vibrate&&navigator.vibrate([300,100,300]);render()}},250)}
function stopDrill(){if(drill){clearTimeout(drill.t);drill=null;awake(false)}}
// 6 rounds of 30 s work, 30 s rest, calling a random corner every 2.5 s.
function runDrill(){const d=drill;if(!d)return;const t=(Date.now()-d.start)/1000,round=Math.floor(t/60)+1,work=t%60<30;
 if(round>6){stopDrill();render();return}
 let c='Rest';if(work){const o=CORNERS.filter(x=>x!==d.last);c=d.last=o[Math.random()*o.length|0];beep(660,120);
  if(N)N.say(c);else if('speechSynthesis'in window)speechSynthesis.speak(new SpeechSynthesisUtterance(c))}
 d.text=c;d.round=round;render();d.t=setTimeout(runDrill,work?2500:1000)}
const A={
 set(){const i=info();if(!i.goal)return;const e=ensure(i),n=i.step?shown(i):0;e.s++;e.g=i.goal;e.m=i.main;e.r.push(n);const best=i.step&&i.key!=='base'&&n>i.max;if(best)setMax(i.key,n);
  // Burst: the last set of a block goes to failure; sets past the plan are all-out extras. Both pay bonus points.
  const over=i.burst&&i.step?Math.min(20,Math.max(0,Math.round((n-i.target)/(i.hang?5:1)))):0,bonus=i.burst?(i.burst===2?15:5)+2*over+(best?25:0):0;
  (e.b=e.b||[]).push(bonus);(e.q=e.q||[]).push(i.key+(i.burst===2?'+':i.burst?'*':''));record();const now=Date.now(),linked=S.last&&S.last.d===i.k&&now-S.last.at<=(S.window||5)*60000;S.chain=linked?(S.chain||0)+1:1;S.last={d:i.k,at:now};if(i.goal>1)startRest();
  if(e.s===i.goal)play('done',{color:i.p.c,title:i.p.n+' done',sub:points()+' points this week',week:weekColors()});
  else if(best)play('pb',{title:i.move,old:i.max+'',neu:n+''});else if(i.burst)play('burst',{color:i.p.c,n:bonus});else play(S.chain>1?'combo':'set',{color:i.p.c,n:S.chain})},
 window(){S.window={3:5,5:10,10:3}[S.window||5]},
 rate(h){const e=entry(today());if(e){e.h=+h;play('rate',{n:+h})}},
 walk(){const d=today(),w=S.walk.find(x=>x.d===d);if(w)w.km++;else S.walk.push({d,km:1});buzz('tap')},
 jump(){const broad=parseInt(document.getElementById('broad').value)||0,vert=parseInt(document.getElementById('vert').value)||0,d=today();
  if(!(broad>=30&&broad<=400)&&!(vert>=5&&vert<=150))return alert('Enter a broad jump or a vertical in cm');
  const was=S.jump.filter(j=>j.d!==d),mine=S.jump.find(j=>j.d===d)||{d};if(broad>=30&&broad<=400)mine.broad=Math.max(mine.broad||0,broad);if(vert>=5&&vert<=150)mine.vert=Math.max(mine.vert||0,vert);S.jump=was.concat(mine);
  for(const[key,name]of [['broad','Broad jump'],['vert','Vertical']]){const best=Math.max(0,...was.map(j=>j[key]||0));if(best&&mine[key]>best)return play('pb',{title:name,old:best+' cm',neu:mine[key]+' cm'})}buzz('tap')},
 undo(){const i=info(),e=i.done;if(!e)return;if(e.s){e.s--;e.r.pop();e.b&&e.b.pop();e.q&&e.q.pop();S.chain=Math.max(0,(S.chain||0)-1)}if(!e.s&&!e.plyo)S.log=S.log.filter(x=>x!==e)},
 rep(v){buzz('tap');const i=info();S.rep={d:i.k,f:i.key,b:i.burst,n:Math.max(1,shown(i)+Number(v)*(i.hang?5:1))}},
 max(v){const[key,d]=v.split(',');setMax(key,maxOf(key)+Number(d)*(holds(key)?5:1));S.rep=null},
 up(key){const lv=S.level[key]||0,l=ladder(key),next=l[lv+1];if(!next||maxOf(key)<l[lv][1])return;const from=['push','pull','legs'].map(part),s0=strength();S.level[key]=lv+1;record();S.rep=null;
  play('up',{color:info().p.c,old:l[lv][0],neu:next[0],from,to:['push','pull','legs'].map(part),s0,s1:strength()})},
 pick(f){const i=info();if(i.done||f===i.id)return;if(f!==i.due&&!confirm('Off cycle. Switch to '+P[f].n+'?'))return;S.pick={d:i.k,f};S.rep=null},
 sore(){if(confirm('Sore? Take today as rest?'))S.pick={d:today(),f:'rest'}},
 skip(){clearInterval(timer);left=0;awake(false)},
 secs(){S.rest=S.rest>=150?60:S.rest+30},
 tab(t){tab=t;if(t!=='shadow')stopDrill()},
 saveDay(){save();N&&N.saveDay()},
 sheet(){const u=prompt('Paste your Apps Script web app link',N.sheetUrl());if(u!==null&&!N.setSheetUrl(u))alert('The link must start with https://script.google.com/')},
 drill(){if(drill)stopDrill();else{drill={start:Date.now()};awake(true);runDrill()}},
 weigh(){const kg=parseFloat(document.getElementById('kg').value),fat=parseFloat(document.getElementById('fat').value);
  if(!(kg>=30&&kg<=250))return alert('Enter your weight in kg');const d=today();
  S.weigh=S.weigh.filter(w=>w.d!==d).concat({d,kg,fat:fat>=3&&fat<=70?fat:null})},
 goal(){const v=parseFloat(prompt('Target weight in kg',S.goal||''));if(v>=30&&v<=250)S.goal=v},
 export(){if(N)return N.exportData(JSON.stringify(S));const a=document.createElement('a');a.href=URL.createObjectURL(new Blob([JSON.stringify(S)],{type:'application/json'}));a.download='banki-backup-'+today()+'.json';a.click()},
 import(){if(N)return N.importData();const f=document.createElement('input');f.type='file';f.accept='.json,application/json';f.onchange=async()=>{try{const d=JSON.parse(await f.files[0].text());
   if(!Array.isArray(d.log)||!Array.isArray(d.weigh))throw 0;if(!confirm('Replace everything here with this backup?'))return;Object.assign(S,migrate(d));fill();save();render()}catch(e){alert('That is not a tracker backup')}};f.click()}};
const btn=(a,v,label,cls='',extra='')=>`<button class="${cls}" data-a="${a}" data-v="${v}" ${extra}>${label}</button>`;
const stepper=(a,label)=>`<div class="row">${btn(a,-1,'−')}<div class="grow" style="text-align:center">${label}</div>${btn(a,1,'+')}</div>`;
const mix=()=>{const w=['push','pull','legs'].map(f=>part(f)**2),t=w[0]+w[1]+w[2]||1,c=['push','pull','legs'].map(f=>[1,3,5].map(n=>parseInt(P[f].c.slice(n,n+2),16)));
 return'rgb('+[0,1,2].map(n=>Math.round(c.reduce((a,x,j)=>a+x[n]*w[j],0)/t)).join(',')+')'};
// Three axes, one for each ladder, scaled to the strongest so the shape always reads.
function balance(){const L=['push','pull','legs'],v=L.map(part),top=Math.max(...v)||1,dir=[[0,-1],[.866,.5],[-.866,.5]],at=(j,r)=>(100+dir[j][0]*r)+','+(92+dir[j][1]*r),col=mix(),best=v.indexOf(Math.max(...v));
 return`<svg class="radar" viewBox="0 0 200 160">${[1,.66,.33].map(q=>`<polygon points="${[0,1,2].map(j=>at(j,70*q)).join(' ')}" fill="none" stroke="#262626"/>`).join('')}
 <polygon points="${[0,1,2].map(j=>at(j,70*v[j]/top)).join(' ')}" fill="${col}" fill-opacity=".35" stroke="${col}" stroke-width="2.5" stroke-linejoin="round"/>
 ${L.map((f,j)=>`<circle cx="${at(j,70*v[j]/top).split(',')[0]}" cy="${at(j,70*v[j]/top).split(',')[1]}" r="4.5" fill="${P[f].c}"/><text x="${[100,176,24][j]}" y="${[12,146,146][j]}" fill="${P[f].c}" text-anchor="middle" font-size="12">${P[f].n} ${Math.round(v[j])}</text>`).join('')}</svg>
 <p class="soft" style="text-align:center">Furthest along: <b style="color:${P[L[best]].c}">${P[L[best]].n}</b></p>`}
function line(vals,goal,color='#fff'){if(vals.length<2)return'<p class="soft">Needs two entries</p>';const all=goal?vals.concat(goal):vals,lo=Math.min(...all),hi=Math.max(...all),y=v=>75-((v-lo)/(hi-lo||1))*70;
 const id='g'+color.slice(1),x=n=>2+n*96/(vals.length-1),pts=vals.map((v,n)=>x(n)+','+y(v)).join(' '),last=vals[vals.length-1];
 return`<div class="chart"><svg viewBox="0 0 100 80" preserveAspectRatio="none"><defs><linearGradient id="${id}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="${color}" stop-opacity=".28"/><stop offset="1" stop-color="${color}" stop-opacity="0"/></linearGradient></defs>
 ${[5,40,75].map(g=>`<line x1="0" x2="100" y1="${g}" y2="${g}" stroke="#1f1f1f" vector-effect="non-scaling-stroke"/>`).join('')}
 <polygon points="2,80 ${pts} 98,80" fill="url(#${id})"/><polyline fill="none" stroke="${color}" stroke-width="2.5" stroke-linejoin="round" stroke-linecap="round" vector-effect="non-scaling-stroke" points="${pts}"/>${goal?`<line x1="0" x2="100" y1="${y(goal)}" y2="${y(goal)}" stroke="#4ADE80" stroke-dasharray="4" vector-effect="non-scaling-stroke"/>`:''}</svg><i style="left:98%;top:${y(last)}px;background:${color}"></i></div>`}
// Consecutive 7-day blocks, newest first, with all four training days.
function streak(){const k=today(),full=w=>S.log.filter(e=>e.f!=='rest'&&e.f!=='core'&&e.s>0&&gap(e.d,k)>=w*7&&gap(e.d,k)<w*7+7).length>=4;
 let n=0,w=full(0)?0:1;while(full(w)){n++;w++}return n}
const deload=()=>{const w=Math.floor(gap(START,today())/7)+1;return w>0&&w%6===0};
function todayView(){const i=info(),p=i.p,away=gap(i.k,START),week=S.log.filter(e=>e.s>0&&e.f!=='rest'&&e.f!=='core'&&gap(e.d,i.k)>=0&&gap(e.d,i.k)<7).length;
 const each=i.key==='legs'?i.lv>1:i.key==='hams'?(i.lv===1||i.lv>=5):i.key==='calf'&&i.lv>=1;
 let h=`<p class="soft">${new Date().toDateString().slice(0,10)} · ${away>0?'Starts in '+away+' d':'day '+(1-away)+' · '+week+'/6 this week'} · streak ${streak()} · ${points()} pts</p>
 <div class="row chips">${FOCI.map(f=>btn('pick',f,P[f].s,'',`style="color:${P[f].c};border-color:${f===i.id?P[f].c:'#3d3d3d'}" aria-label="${P[f].n}"`)).join('')}</div>
 <h1>${p.s} ${p.n}</h1><div class="hero">${i.goal?i.sets+' of '+i.goal:'Rest day'}</div>${i.goal&&i.sets>i.goal?`<p class="soft" style="color:#FFC247">+${i.sets-i.goal} burst</p>`:''}`;
 if(isDeload(i.k))h+='<p class="soft">Deload week: half the sets</p>';
 h+=i.key==='iso'?`<p><b>${i.move}</b></p><p class="soft">${ISO[i.ix%2][1]}. Hold steady and breathe, no bouncing.</p>`:i.key==='plyo'?`<p><b>${i.move}</b></p><p class="soft">${PLYO[i.sets%3][1]}. Full rest, land softly.${jumpDue(i.k)?' <b>Jump test due: see Trends.</b>':''}</p>`:i.step?`<p><b>${i.move}</b></p>${stepper('rep',shown(i)+(i.hang?' s':' reps')+(each?'/leg':''))}`:i.key==='core'?`<p><b>${CORE[i.ix%3][0]}</b></p><p class="soft">${CORE[i.ix%3][1]}. Stop before your hips sag.</p>`:i.key==='rdl'?'<p><b>Single-leg deadlift</b></p><p class="soft">10 per leg. Flat back, lower slowly.</p>':`<p class="soft">${p.note}</p>`;
 if(i.burst)h+=`<p class="burst">${i.burst===2?'BURST SET · all out':'FINISHER · to failure'}. Log what you really got: ${i.burst===2?'+15':'+5'} pts, +2 per rep over ${i.target}.</p>`;
 if(i.goal)h+=`<div class="bar">${Array.from({length:i.goal},(_,n)=>`<i class="${n<i.sets?'on':''}${n<i.pre||n>=i.pre+i.main?' extra':''}"></i>`).join('')}</div>
  ${i.plan.length>1?`<p class="soft">${i.plan.map(([x,n])=>WORD[x]+' '+n).join(' → ')}</p>`:''}
  <div class="row">${btn('set',0,i.goal===1?'Done':i.burst===2?'+ Burst set':'+1 set','main grow')}${btn('undo',0,'Undo')}</div>`;
 if(i.id==='court'&&i.sets)h+=`<h2>How hard was it?</h2><div class="row">${['Easy','Solid','Smashed it'].map((w,n)=>btn('rate',n+1,w,i.done.h===n+1?'main grow':'grow')).join('')}</div>`;
 if(left)h+=`<div class="row"><b class="grow" id="rest">Rest ${left} s</b>${btn('skip',0,'Skip')}</div>`;
 // One ladder per focus, plus hamstrings on leg day, whichever block is up.
 for(const key of (ladder(i.id).length?[i.id]:[]).concat(i.id==='legs'?['hams','calf']:i.id==='pull'?['rear']:i.id==='push'&&pikeOpen()?['pike']:[])){const l=ladder(key),lv=S.level[key]||0,max=maxOf(key),hang=holds(key),nx=l[lv+1],gate=l[lv][1];
  h+=`<h2>${key==='hams'?'Hamstring progress':key==='pike'?'Pike progress':key==='calf'?'Calf progress':key==='rear'?'Rear delt progress':'Progress'}</h2><div class="row">${btn('max',key+',-1','−')}<div class="grow" style="text-align:center">My max ${max}${hang?' s':''}</div>${btn('max',key+',1','+')}</div>`;
  h+=nx&&max>=gate?`<div class="row">${btn('up',key,'Move up to '+nx[0],'main grow')}</div>`:`<p class="soft">${gap((S.tested||{})[key]||START,i.k)>=(key==='pull'?7:14)?'Retest your max today':nx?(gate-max)+(hang?' s':' reps')+' to '+nx[0]:'Top level. Add reps'}</p>`;
  h+=l.map((m,n)=>`<p class="${n===lv?'':'soft'}" style="${n===lv?'color:'+p.c+';font-weight:700':''}">${n+1}. ${m[0]} · ${n===lv?'now':n<lv?'done':'at '+l[n-1][1]}</p>`).join('')}
 h+=`<div class="row">${!i.sets&&i.id!=='rest'?btn('sore',0,'Sore?','grow'):''}${btn('secs',0,'Rest timer '+S.rest+' s','grow')}${btn('window',0,'Combo window '+(S.window||5)+' min','grow')}</div>`;
 const km=(S.walk.find(w=>w.d===i.k)||{}).km||0;h+=`<div class="row">${btn('walk',0,'Walked 1 km'+(km?' · '+km+' today':''),'grow')}</div>`;
 h+=`<h2>This week</h2><div class="grid">${Array.from({length:7},(_,n)=>{const d=back(i.k,6-n),e=entry(d);return`<span>${'SMTWTFS'[new Date(d).getUTCDay()]}<br><b style="color:${e?P[e.f].c:'#5e5e5e'}">${e?P[e.f].s:'·'}</b></span>`}).join('')}</div>`;
 h+=`<p class="soft">Next: ${P[CYCLE[(at(slot(i.k),i.id)+1)%7]].n}${S.last&&S.last.d===i.k&&i.sets?' · last set '+Math.floor((Date.now()-S.last.at)/60000)+' min ago':''}</p>`;
 if(N)h+=`<div class="row">${btn('saveDay',0,'Save day to sheet','grow')}${btn('sheet',0,'Sheet link')}</div>`;
 return h}
function jumps(){const all=S.jump.slice().sort((a,b)=>a.d<b.d?-1:1),row=(key,name)=>{const v=all.filter(j=>j[key]).map(j=>j[key]);return`<p>${name} ${v.length?'<b>'+v[v.length-1]+' cm</b> <span class="soft">best '+Math.max(...v)+'</span>':'<span class="soft">not tested</span>'}</p>${line(v,null,'#C084FC')}`};
 return`<h2>Explosiveness</h2><p class="soft">Every 2 weeks, fresh, best of 3. Broad jump: toes behind a line, measure to your rearmost heel. Vertical: wall tap minus standing reach.</p><div class="row"><input id="broad" inputmode="numeric" placeholder="broad cm"><input id="vert" inputmode="numeric" placeholder="vertical cm">${btn('jump',0,'Add')}</div>${row('broad','Broad jump')}${row('vert','Vertical')}`}
function trendView(){const w=S.weigh.slice().sort((a,b)=>a.d<b.d?-1:1),k=today(),last=w[w.length-1],recent=w.filter(x=>gap(x.d,k)<7);
 return`<h2>Weigh in</h2><div class="row"><input id="kg" inputmode="decimal" placeholder="kg"><input id="fat" inputmode="decimal" placeholder="fat %">${btn('weigh',0,'Add')}</div>
 <h2>Weight ${last?last.kg+' kg':''}</h2><p class="soft">${recent.length?'7-day average '+(recent.reduce((a,x)=>a+x.kg,0)/recent.length).toFixed(1):''}</p>${line(w.map(x=>x.kg),S.goal,'#4DA3FF')}
 <div class="row">${btn('goal',0,S.goal?'Goal '+S.goal+' kg':'Set goal weight')}</div>
 <h2>Body fat ${last&&last.fat?last.fat+'%':''}</h2>${line(w.filter(x=>x.fat!=null).map(x=>x.fat),null,'#FFC247')}
 <div class="tiles"><div><p class="soft">Strength</p><b>${strength()}</b><p class="soft">${strength()-(S.base??strength())>=0?'+':''}${strength()-(S.base??strength())} since day 1</p></div>
 <div><p class="soft">Consistency</p><b>${consistency()<0?'–':consistency()+'%'}</b><p class="soft">${consistency()<0?'from first set':'last 4 weeks'}</p></div></div>
 <p class="soft">Next point: ${milestone()}</p>${line((S.score||[]).map(e=>e.v),null,'#C084FC')}
 ${jumps()}
 <h2>Balance</h2>${balance()}
 <h2>Last 5 weeks</h2><div class="grid heat">${Array.from({length:35},(_,n)=>{const e=entry(back(k,34-n));return`<span style="${e?'background:'+P[e.f].c+';color:#000':''}">${e?P[e.f].s:''}</span>`}).join('')}</div>
 <h2>Backup</h2><div class="row">${btn('export',0,'Save backup','grow')}${btn('import',0,'Restore','grow')}</div>`}
function shadowView(){return`<h2>Shadow footwork</h2><p class="soft">6 rounds: 30 s on, 30 s off. Start in the centre, go to the corner called, recover.</p>
 <div id="call">${drill?drill.text:'Ready'}</div><p class="soft" style="text-align:center">${drill?'Round '+drill.round+' of 6':''}</p><div class="row">${btn('drill',0,drill?'Stop':'Start','main grow')}</div>`}
function render(){const i=info();document.body.style.setProperty('--c',i.p.c);
 const typing=document.activeElement&&document.activeElement.tagName==='INPUT';if(typing)return;
 document.getElementById('app').innerHTML=tab==='today'?todayView():tab==='trends'?trendView():shadowView();
 document.getElementById('nav').innerHTML=[['today','Today'],['shadow','Shadows'],['trends','Trends']].map(([t,n])=>btn('tab',t,n,t===tab?'on':'')).join('')}
document.addEventListener('click',e=>{const b=e.target.closest('[data-a]');if(!b)return;A[b.dataset.a](b.dataset.v);save();if(['undo','pick','sore','secs','window','skip','max','weigh'].includes(b.dataset.a))buzz('tap');if(document.activeElement)document.activeElement.blur();render()});
document.addEventListener('visibilitychange',()=>{if(!document.hidden)reload()});
function go(t){tab=t==='weigh'?'trends':t;stopDrill();render();if(t==='weigh')document.getElementById('kg').focus()}
baseline();go(location.hash.slice(1)||'today');
if((location.hash.slice(1)||'today')==='today')play('open',{v:['push','pull','legs'].map(part)});

function restore(t){try{const d=JSON.parse(t);if(!Array.isArray(d.log)||!Array.isArray(d.weigh))throw 0;if(!confirm('Replace everything here with this backup?'))return;Object.assign(S,migrate(d));save();render()}catch(e){alert('That is not a tracker backup')}}
