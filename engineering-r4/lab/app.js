'use strict';
const $=id=>document.getElementById(id), form=$('controls'), button=form.querySelector('button[type=submit]');
let revision=0, active=null, snapshot=null, theme=0;
const fields=['soc','event','extra','wait','idle','strict','sequence','capacity','efficiency','reserve','multiplier','plug'];
const presets={normal:{},low:{soc:'19'},outage:{event:'OFFLINE'},fallback:{event:'NO_FALLBACK',strict:false}};
const percentage=v=>Number.isFinite(v)?`${v.toFixed(2)}%`:'—';
function status(msg,kind=''){ $('status').textContent=msg; $('status').dataset.kind=kind; }
function clear(msg,kind=''){status(msg,kind);$('choices').replaceChildren();$('energy').replaceChildren();$('excluded').textContent='—';$('trace').replaceChildren();for(const id of ['metricSoc','metricArrival','metricBackup'])$(id).textContent='—';snapshot=null;$('export').disabled=true;}
function invalidate(){revision++;active?.abort();active=null;clear('입력 변경 · 다시 평가하세요');button.disabled=false;}
function defaults(){for(const k of fields){const el=$(k);if(el.type==='checkbox')el.checked=el.defaultChecked;else if(el.tagName==='SELECT')el.selectedIndex=0;else el.value=el.defaultValue;}}
$('theme').addEventListener('click',()=>{theme=(theme+1)%3;document.body.className=['','light','contrast'][theme];});
form.addEventListener('input',invalidate);form.addEventListener('reset',invalidate);
for(const b of form.querySelectorAll('[data-preset]'))b.addEventListener('click',()=>{defaults();for(const [k,v] of Object.entries(presets[b.dataset.preset])){if($(k).type==='checkbox')$(k).checked=v;else $(k).value=v;}invalidate();});
async function health(){try{const res=await fetch('/health',{cache:'no-store'});if(!res.ok)throw Error();$('health').textContent='LOCAL ENGINE / READY';}catch{$('health').textContent='로컬 서버 확인 필요';}}
health();
function bar(name,value,reserve){if(!Number.isFinite(value))return;const row=document.createElement('div');row.className='energy-row';row.dataset.low=String(value<reserve);const l=document.createElement('span'),v=document.createElement('strong'),p=document.createElement('progress');l.textContent=name;v.textContent=percentage(value);p.max=100;p.value=Math.max(0,Math.min(100,value));p.setAttribute('aria-label',`${name} ${percentage(value)}`);row.append(l,v,p);$('energy').append(row);}
form.addEventListener('submit',async e=>{
 e.preventDefault();const id=++revision;active?.abort();const controller=new AbortController();active=controller;button.disabled=true;clear('실제 Kotlin 엔진 평가 중…');
 const input=Object.fromEntries(fields.map(k=>[k,k==='strict'?String($(k).checked):$(k).value]));const query=new URLSearchParams(input);const start=performance.now();const timer=setTimeout(()=>controller.abort(),15000);
 try{const response=await fetch('/evaluate?'+query,{signal:controller.signal,cache:'no-store'});if(!response.ok)throw Error(`HTTP ${response.status}`);const r=await response.json();if(id!==revision)return;
 const last=r.trace.at(-1), invalid=['STALE','CONFLICT','EXPIRED','INVALID','REJECTED'].includes(last.event)||last.revision!==r.trace[0].revision;
 status(invalid?`검토 무효화 / ${last.event} · 아래는 최초 가상 평가 기록`:`최초 가상 평가: ${r.decision} / ${r.reason}`,invalid||r.decision==='BLOCKED'?'bad':r.decision==='DEGRADED'?'warn':'ok');
 const first=r.choices[0], reserve=Number(input.reserve);$('metricSoc').textContent=percentage(Number(input.soc));$('metricArrival').textContent=percentage(first?.stressed);$('metricBackup').textContent=percentage(first?.backupArrival);bar('출발',Number(input.soc),reserve);if(first){bar('명목 도착',first.nominal,reserve);bar('스트레스 도착',first.stressed,reserve);bar('실패 후 대체 도착',first.backupArrival,reserve);}
 for(const [i,c] of r.choices.entries()){const node=document.createElement('article');node.className='candidate';const title=document.createElement('strong');title.textContent=`${i+1}. Station ${c.id} / ${c.risk}`;const content=document.createElement('p');content.textContent=`명목 SoC ${percentage(c.nominal)} · 스트레스 SoC ${percentage(c.stressed)} · 대체 ${c.backup??'없음'}${c.backupArrival===null?'':` / ${percentage(c.backupArrival)} / 누적 ${c.backupMinutes}분`}`;const note=document.createElement('small');note.textContent=`가상 도착 시간 ${c.minutes}분 · 최초 평가의 후보`;node.append(title,content,note);$('choices').append(node);}
 $('excluded').textContent=Object.entries(r.excluded).map(([k,v])=>`${k}: ${v}`).join('\n')||'—';
 for(const t of r.trace){const li=document.createElement('li');li.textContent=`${t.event} · rev ${t.revision} · t=${t.tick}s · preview ${t.previewActive?'ON':'OFF'} · acknowledged ${t.acknowledged?'YES':'NO'} · ${t.decision??'—'}`;$('trace').append(li);}
 snapshot={mode:'SIMULATION',input,result:r,clientRoundTripMs:Math.round(performance.now()-start)};$('export').disabled=false;
 }catch(err){if(id===revision)clear('평가 실패 · 이전 결과 폐기 · 서버 확인 후 다시 실행','bad');}finally{clearTimeout(timer);if(id===revision){button.disabled=false;active=null;}}
});
$('export').addEventListener('click',()=>{if(!snapshot)return;const url=URL.createObjectURL(new Blob([JSON.stringify(snapshot,null,2)],{type:'application/json'}));const a=document.createElement('a');a.href=url;a.download='chargeguardian-simulation.json';a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);});
