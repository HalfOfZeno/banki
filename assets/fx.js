'use strict';
// One timeline per moment. Picture and haptics read the same times, so they cannot drift. Fx.java mirrors this.
const FX={
 set:{ms:700,buzz:[[0,90]]},
 combo:{ms:700,buzz:[[0,90],[150,40]]},
 burst:{ms:900,buzz:[[0,110],[130,50],[260,110],[420,40]]},
 done:{ms:3900,buzz:[[450,15],[580,20],[710,25],[840,35],[1150,250],[1550,40],[1870,40],[2190,40],[2800,30],[3100,15],[3220,15],[3340,15]]},
 up:{ms:3500,buzz:[[0,20],[140,20],[280,20],[420,200],[2000,15],[2180,15],[2360,15],[2540,15],[2900,120]]},
 pb:{ms:1600,buzz:[[300,60],[420,140]]},
 rate:{ms:900,buzz:[[0,40],[80,90]]},
 open:{ms:1500,buzz:[[600,12],[780,12],[960,20]]},
 tap:{ms:0,buzz:[[0,30],[100,30]]}};
const HUES=['#4DA3FF','#FF6B6B','#4ADE80','#FFC247','#C084FC'];
function pattern(kind){const out=[];let at=0;for(const[t,d]of FX[kind].buzz){out.push(t-at,d);at=t+d}return out} // [wait, buzz, wait, buzz]
const clamp=x=>Math.max(0,Math.min(1,x)),ease=x=>1-(1-clamp(x))**3,back_=x=>{x=clamp(x)-1;return 1+2.7*x**3+1.7*x*x};
function fxDraw(g,w,h,kind,t,d){const u=Math.min(w,h)/100,cx=w/2,cy=h*.42;g.clearRect(0,0,w,h);
 const fill=(c,a)=>{g.globalAlpha=clamp(a);g.fillStyle=c;g.fillRect(0,0,w,h);g.globalAlpha=1};
 const flash=(at,c,len=420,top=.85)=>{const k=(t-at)/len;if(k>=0&&k<1)fill(c,top*(1-k))};
 const ring=(x,y,r,c,a,lw=1)=>{if(a<=0||r<=0)return;g.globalAlpha=clamp(a);g.strokeStyle=c;g.lineWidth=lw*u;g.beginPath();g.arc(x,y,r,0,7);g.stroke();g.globalAlpha=1};
 const burst=(at,x,y,n,cols,v)=>{const a=(t-at)/1000;if(a<0||a>1.1)return;for(let i=0;i<n;i++){const th=i*2.399963,s=v*u*(.35+(i*.754877)%1),r=s*(1-Math.exp(-3.5*a));
   g.globalAlpha=clamp(1-a/1.1);g.fillStyle=cols[i%cols.length];g.beginPath();g.arc(x+Math.cos(th)*r,y+Math.sin(th)*r+28*u*a*a,u*(.7+(i%3)*.45),0,7);g.fill()}g.globalAlpha=1};
 const text=(s,x,y,size,c,a=1)=>{if(a<=0)return;g.globalAlpha=clamp(a);g.fillStyle=c;g.font=`700 ${size}px sans-serif`;const m=g.measureText(s).width;if(m>w*.92){g.font=`700 ${size*w*.92/m}px sans-serif`}g.textAlign='center';g.textBaseline='middle';g.fillText(s,x,y);g.globalAlpha=1};
 // Vertices sit around the centroid, so scaling never drifts off centre.
 const tri=(x,y,r,c)=>{g.fillStyle=c;g.beginPath();for(let i=0;i<3;i++){const a=-Math.PI/2+i*2.0944;g.lineTo(x+r*Math.cos(a),y+r*Math.sin(a))}g.closePath();g.fill()};
 const poly=(v,r,c,line)=>{g.beginPath();for(let i=0;i<3;i++){const a=-Math.PI/2+i*2.0944;g.lineTo(cx+r*v[i]*Math.cos(a),cy+r*v[i]*Math.sin(a))}g.closePath();if(line){g.strokeStyle=c;g.lineWidth=u;g.stroke()}else{g.globalAlpha=.35;g.fillStyle=c;g.fill();g.globalAlpha=1;g.strokeStyle=c;g.lineWidth=u;g.stroke()}};
 if(kind==='set'||kind==='combo'||kind==='burst'){flash(0,kind==='burst'?'#FFC247':'#fff',kind==='burst'?500:350,.8);ring(cx,h*.82,u*(4+80*ease(t/600)),d.color,1-t/600,1.6);
   const k=back_((t-150)/220);if(kind==='burst'&&t>=120)text('+'+d.n,w*.78,h*.24,u*(16+Math.min(d.n/10,6)*3)*(3-2*k),'#FFC247',1-clamp((t-700)/200));if(kind==='combo'&&t>=150)text('×'+d.n,w*.78,h*.24,u*(12+Math.min(d.n,5)*3)*(3-2*k),HUES[(d.n-1)%5],1-clamp((t-550)/150))}
 if(kind==='done'){fill('#000',Math.min(.94,t/200)*(1-clamp((t-3700)/200)));
   if(t<1150){for(let i=0;i<4;i++){const k=(t-i*130)/450;if(k>=0&&k<1)ring(cx,cy,u*60*(1-k*k)+u,d.color,.2+k)}
     tri(cx,cy,u*18*(1-.85*ease(t/900)),d.color)}
   else{const s=back_((t-1150)/450);if(t<2450){tri(cx,cy,u*24*s,d.color);text(d.title,cx,h*.7,u*9,'#fff',(t-1300)/200)}
     ring(cx,cy,u*90*ease((t-1150)/700),d.color,1-(t-1150)/700,1.6);ring(cx,cy,u*70*ease((t-1270)/700),'#fff',t<1270?0:1-(t-1270)/700)}
   flash(1150,'#fff');burst(1150,cx,cy,90,HUES,70);[[.25,.3],[.75,.26],[.5,.5]].forEach(([x,y],i)=>{flash(1550+i*320,HUES[i],300,.3);burst(1550+i*320,w*x,h*y,46,[HUES[i],'#fff'],45)});
   if(t>=2450){const cw=w*.11,gap=w*.015,x0=cx-(7*cw+6*gap)/2;for(let i=0;i<7;i++){const flip=i===6?(t-2500)/600:1,sx=i===6?Math.abs(Math.cos(clamp(flip)*Math.PI*2)):1,
       hop=t>3100+i*60&&t<3420+i*60?Math.sin((t-3100-i*60)/320*Math.PI)*u*7:0,c=i===6&&flip<.25?'#222':d.week[i]||'#222';
       g.fillStyle=c;g.fillRect(x0+i*(cw+gap)+cw*(1-sx)/2,cy-cw/2-hop,cw*sx,cw)}
     text(d.title,cx,h*.62,u*9,'#fff');text(d.sub,cx,h*.74,u*6,'#9e9e9e')}}
 if(kind==='up'){fill('#000',Math.min(.95,t/150)*(1-clamp((t-3300)/200)));const card=(s,y,bg,fg,sc)=>{const bw=Math.min(w*.86,u*140)*sc,bh=u*17*sc;g.fillStyle=bg;g.fillRect(cx-bw/2,y-bh/2,bw,bh);text(s,cx,y,u*7*sc,fg)};
   if(t<420)card(d.old,cy+(Math.floor(t/45)%2?1:-1)*u*2*(t/420),'#222','#9e9e9e',1);
   else if(t<1200){card(d.neu,cy,d.color,'#000',.2+.8*back_((t-420)/400));text('NEW STEP',cx,cy+u*20,u*6,'#fff')}
   else{const k=back_((t-1200)/800),top=Math.max(...d.from,...d.to)||1,v=d.from.map((a,i)=>(a+(d.to[i]-a)*k)/top),r=u*30;
     poly([1,1,1],r,'#333',1);poly(v,r,d.color);text(Math.round(d.s0+(d.s1-d.s0)*ease((t-2000)/900))+'',cx,h*.76,u*16*(t>2900?1+.3*Math.sin(clamp((t-2900)/300)*Math.PI):1),'#fff');text(d.neu,cx,h*.9,u*6,d.color)}
   flash(420,'#fff');burst(420,cx,cy,80,[d.color,'#888','#fff'],60);flash(2900,d.color,300,.4);burst(2900,cx,h*.76,40,[d.color,'#fff'],40)}
 if(kind==='pb'){fill('#000',Math.min(.92,t/150)*(1-clamp((t-1400)/200)));text(d.title,cx,cy-u*16,u*7,'#fff',t/150);
   text(t<300?d.old:d.neu,cx,cy+u*2,u*20*(t<300?1:2-back_((t-300)/250)),t<300?'#fff':'#FFC247');text('PERSONAL BEST',cx,cy+u*22,u*6,'#FFC247',(t-420)/150);
   flash(300,'#FFC247',420,.5);burst(300,cx,cy,90,['#FFC247','#fff'],60)}
 if(kind==='rate'){flash(0,'#FFC247',300,.45);burst(0,cx,h*.6,60,['#FFC247','#fff'],30+d.n*14)}
 if(kind==='open'){fill('#000',1-clamp((t-1250)/250));const a=1-clamp((t-1250)/250);text('Banki',cx,h*.3,u*14,'#fff',a);
   for(let i=0;i<3;i++){const y=h*.46+i*u*11,bw=Math.min(w*.7,u*110);g.globalAlpha=a;g.fillStyle='#222';g.fillRect(cx-bw/2,y,bw,u*4);g.fillStyle=HUES[i];g.fillRect(cx-bw/2,y,bw*d.v[i]/100*ease((t-i*180)/600),u*4);g.globalAlpha=1}}
}
let fxRun=0;
function buzz(kind){const p=pattern(kind);try{if(window.Android&&Android.buzz)Android.buzz(JSON.stringify(p));else navigator.vibrate&&navigator.vibrate(p.slice(1))}catch(e){}}
function play(kind,data,then){const old=document.getElementById('fx');if(old)old.remove();const c=document.createElement('canvas');c.id='fx';document.body.appendChild(c);
 const w=c.width=innerWidth,h=c.height=innerHeight,g=c.getContext('2d'),id=++fxRun,t0=performance.now();let over=false;
 const end=()=>{if(over)return;over=true;c.remove();then&&then()};buzz(kind);
 if(kind==='set'||kind==='combo'||kind==='burst'||kind==='rate')c.style.pointerEvents='none';else c.onclick=()=>{try{window.Android&&Android.buzz&&Android.buzz('[]')}catch(e){}end()};
 (function f(now){if(over||id!==fxRun)return;const t=(now||t0)-t0;if(t>=FX[kind].ms)return end();fxDraw(g,w,h,kind,Math.max(0,t),data);requestAnimationFrame(f)})()}
