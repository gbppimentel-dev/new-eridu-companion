'use strict';
// ZZZ owns the achievement totals. Keep up to ten finished score estimates
// in this WebView only. Reopening the panel never starts a round.
const ARCADE_ROUNDS=[1,5,10],ARCADE_SCORE_TARGET=30000000;
let arcadeSampleAccount='',arcadeSamples=[];
function rememberArcadeScore(s){
 if(!s.id||!state.uid||s.arcadeAccount!==state.uid||s.action!=='arcade'||
   !s.scoreRun||s.running||s.state!=='complete'||s.roundsDone!==1)return;
 const {value}=arcadeScoreTally(s);
 if(value===null)return;
 if(arcadeSampleAccount!==state.uid){arcadeSampleAccount=state.uid;arcadeSamples=[];}
 if(arcadeSamples.some(r=>r.id===s.id))return;
 arcadeSamples.push({id:s.id,value});
 if(arcadeSamples.length>10)arcadeSamples.shift();
}
function arcadeConsistency(){
 if(arcadeSampleAccount!==state.uid||arcadeSamples.length<2)return '';
 const scores=arcadeSamples.map(r=>r.value).sort((a,b)=>a-b);
 const n=scores.length,i=Math.floor(n/2);
 const median=n%2?scores[i]:Math.round((scores[i-1]+scores[i])/2);
 const hit=scores.filter(v=>v>=ARCADE_SCORE_TARGET).length;
 return `Last ${n} · Median ${fmt(median)} · Low ${fmt(scores[0])} · 30M ${hit}/${n}`;
}
function arcadeGlyph(){
 return `<svg class="arcade-icon" viewBox="0 0 24 24" aria-hidden="true">
  <path d="M2 19h15v-6H6V6h6" fill="none" stroke="currentColor" stroke-width="3.5"/>
  <path d="M10 3h8v6h-8zM20 5h3v2h-3z" fill="currentColor"/><path d="M14 4h2v2h-2z" fill="#111"/>
 </svg>`;
}
function arcadeButton(busy){
 return `<button class="daily-action arcade-launch" onclick="showArcadePlan()" ${busy?'disabled':''}>${arcadeGlyph()}<span>Snake Duel</span></button>`;
}
function arcadeTally(s){
 const rounds=ARCADE_ROUNDS.includes(s.rounds)?s.rounds:0;
 const done=Math.max(0,Math.min(rounds,num(s.roundsDone)));
 const items=Number.isInteger(s.pickups)&&s.pickups>=0?fmt(s.pickups):'—';
 return {rounds,done,items};
}
function arcadeScoreTally(s){
 const score=Number.isSafeInteger(s.arcadeScore)&&s.arcadeScore>=0?s.arcadeScore:null;
 const peak=Number.isInteger(s.arcadeLength)&&s.arcadeLength>0?s.arcadeLength:null;
 return {value:score,score:score===null?'—':fmt(score),length:peak===null?'—':'~'+fmt(peak)};
}
function arcadeRecent(scoreRun){
 const s=routineStatus();
 const here=s.action==='arcade'&&s.arcadeAccount&&s.arcadeAccount===state.uid;
 if(scoreRun){
  if(!here||!s.scoreRun||s.state!=='complete'||s.roundsDone!==1)return '';
  const {score,length}=arcadeScoreTally(s);
  return `<span class="arcade-last">Last Run · Est. Score ${score} · Peak Length ${length}</span>`;
 }
 const {rounds,done,items}=arcadeTally(s);
 return here&&!s.scoreRun&&rounds?
  `<span class="arcade-last">Last Session · ${done}/${rounds} Finished · Est. Items ${items}</span>`:'';
}
function arcadeBlocked(){return !!(routineStatus().running||discPending||discScan.running);}
function arcadeRoundOptions(rounds){
 const options=ARCADE_ROUNDS.map(n=>
  `<button aria-pressed="${rounds===n}" onclick="showArcadePlan(${n})">
    <span>${n} ${n===1?'Round':'Rounds'}</span><small>~${n===1?'20s':dailyClock(n*20000)}</small>
   </button>`).join('');
 return `<div class="arcade-choices" role="group" aria-label="Session Length">${options}</div>
  <p class="arcade-note">Check Achievements in ZZZ for your exact item total.</p>`;
}
function showArcadePlan(rounds=1,scoreRun=false){
 if(arcadeBlocked())return toast('Wait For The Current Task To Finish');
 if(!ARCADE_ROUNDS.includes(rounds))return;
 const goal=scoreRun?'<small>World Devourer</small><h3>30,000,000 Points</h3>':
  '<small>Omnivorous</small><h3>Collect 300 Items</h3>';
 const strategy=`<div class="arcade-strategy">
   <strong>One Full Round · Controller Only</strong>
   <p>${arcadeConsistency()||'Tracks Rivals · Checks Exits · Targets Yellow Snakes'}</p>
  </div>
  <p class="arcade-note">Experimental · Scores are estimates from this session.</p>`;
 dailyDialog('Solo Snake Duel',`<section class="arcade-plan ${scoreRun?'arcade-score':'arcade-items'}">
  <div class="arcade-mode" role="group" aria-label="Snake Duel Goal">
   <button aria-pressed="${!scoreRun}" onclick="showArcadePlan(${rounds})">${dailyIcon('gift')}Item Collection</button>
   <button aria-pressed="${scoreRun}" onclick="showArcadePlan(${rounds},true)">${dailyIcon('route')}High Score</button>
  </div>
  <div class="arcade-goal">
    <div>${goal}${arcadeRecent(scoreRun)}</div>
    ${arcadeGlyph()}
  </div>
  <p>${dailyIcon('controller')}<span>Pause a solo round or leave the results screen open.</span></p>
  ${scoreRun?strategy:arcadeRoundOptions(rounds)}
  <div class="daily-plan-footer"><span>Hold L3 + R3 For 1s To Stop</span>
   ${scoreRun?dailyButton('Play For Score','startArcade(1,true)','play',true):
     dailyButton('Collect Items',`startArcade(${rounds})`,'play',true)}
  </div>
 </section>`);
}
function startArcade(rounds,scoreRun=false){
 if(!ARCADE_ROUNDS.includes(rounds)||typeof scoreRun!=='boolean'||(scoreRun&&rounds!==1))return;
 if(!$('#modal').open||!$('#modal-body '+(scoreRun?'.arcade-score':'.arcade-items')))return;
 if(!sessionReady||state.session!=='connected')return toast('Wait For Your Linked Game Session');
 if(arcadeBlocked())return toast('Wait For The Current Task To Finish');
 const plan=scoreRun?{rounds:1,scoreRun:true}:{rounds};
 if(native('daily','arcade',JSON.stringify(plan)))closeModal();
}
function stopArcade(){
 const s=routineStatus();
 if(s.running&&s.action==='arcade')native('daily','stop','{}');
}
function arcadeMini(s){
 const {rounds,done,items}=arcadeTally(s);
 const elapsed=s.startedAt?Math.max(0,Date.now()-num(s.startedAt)):num(s.elapsedMs);
 const {value,score,length}=arcadeScoreTally(s);
 const max=s.scoreRun?ARCADE_SCORE_TARGET:rounds;
 const current=s.scoreRun?Math.min(max,value??0):done;
 const known=max&&(!s.scoreRun||value!==null);
 const progress=known?`aria-valuenow="${current}" aria-valuemax="${max}"`:'';
 const metrics=s.scoreRun?`<span>Est. Score ${score} / 30M</span><span>Peak Length ${length}</span>`:
  `<span>${done}/${rounds||'—'} Finished</span><span>Est. Items ${items}</span>`;
 return `<div class="arcade-progress">
  <div class="daily-live-head"><div class="daily-mini-open">${arcadeGlyph()}
    <span><small>Solo Snake Duel${s.scoreRun?' · High Score':''}</small><b>${esc(s.step||'Checking The Board')}</b></span>
  </div></div>
  <div class="daily-progress-track" role="progressbar" aria-label="${s.scoreRun?'Estimated Score':'Rounds Finished'}" ${progress}><i style="width:${known?100*current/max:0}%"></i></div>
  <div class="daily-live-metrics"><span>${dailyClock(elapsed)} Elapsed</span>${metrics}${dailyControl(s)}</div>
  <p class="daily-live-message">${esc(s.message&&s.message!==s.step?s.message:'Hold L3 + R3 For 1s To Stop')}</p>
 </div>`;
}
function paintArcade(banner,s){
 // Keep the Stop target mounted across frequent progress updates and touches.
 const panel=banner.querySelector?.('.arcade-progress');
 if(panel)panel.outerHTML=arcadeMini(s);
 else banner.innerHTML=arcadeMini(s)+dailyButton('Stop','stopArcade()','stop');
}
