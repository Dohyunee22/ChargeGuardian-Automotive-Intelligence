'use strict';
const $=id=>document.getElementById(id); let revision=0, active=null;
const fields=['soc','event','extra','wait','idle','strict','sequence'];
function clear(msg){$('status').textContent=msg;$('choices').replaceChildren();$('excluded').textContent='—';$('trace').replaceChildren();}
$('theme').addEventListener('click',()=>document.body.classList.toggle('light'));
$('controls').addEventListener('input',()=>{revision++;active?.abort();clear('입력 변경 · 다시 평가하세요');$('controls').querySelector('button[type=submit]').disabled=false;});
$('controls').addEventListener('submit',async e=>{
 e.preventDefault();const id=++revision;active?.abort();const controller=new AbortController();active=controller;const button=e.currentTarget.querySelector('button[type=submit]');button.disabled=true;clear('실제 Kotlin 엔진 평가 중…');
 const query=new URLSearchParams(fields.map(k=>[k,k==='strict'?String($(k).checked):$(k).value]));
 try{const response=await fetch('/evaluate?'+query,{signal:controller.signal,cache:'no-store'});if(!response.ok)throw Error('evaluation unavailable');const r=await response.json();if(id!==revision)return;
 const last=r.trace.at(-1); const invalid=['STALE','CONFLICT','EXPIRED','INVALID','REJECTED'].includes(last.event)||last.revision!==r.trace[0].revision;
 $('status').textContent=invalid?`검토 무효화 / ${last.event} · 아래는 최초 가상 평가 기록`: `최초 가상 평가: ${r.decision} / ${r.reason}`;
 for(const c of r.choices){const node=document.createElement('div');node.className='candidate';const title=document.createElement('strong');title.textContent=`Station ${c.id} / ${c.risk}`;const content=document.createElement('div');content.textContent=`명목 SoC ${c.nominal.toFixed(2)}% · 스트레스 SoC ${c.stressed.toFixed(2)}% · 대체 ${c.backup??'없음'}${c.backupArrival===null?'':` / ${c.backupArrival.toFixed(2)}% / 누적 ${c.backupMinutes}분`}`;node.append(title,content);$('choices').append(node);}
 $('excluded').textContent=Object.entries(r.excluded).map(([k,v])=>`${k}: ${v}`).join('\n')||'—';
 for(const t of r.trace){const li=document.createElement('li');li.textContent=`${t.event} · rev ${t.revision} · t=${t.tick}s · preview ${t.previewActive?'ON':'OFF'} · acknowledged ${t.acknowledged?'YES':'NO'} · ${t.decision??'—'}`;$('trace').append(li);}
 }catch(err){if(id===revision)clear('평가 실패 · 이전 결과 폐기');}finally{if(id===revision)button.disabled=false;}
});
