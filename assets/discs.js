'use strict';
// The scanner has its own local inventory, independent of equipped gear and farming.
const DISC_BATCH=64;
let discScan={},discReview='saved',discPending=false,discShown=DISC_BATCH;
const discCovers=new Map(Object.values(CATALOG.equipments.Suits).map(s=>[loc(s.Name),s.Icon]));

function archiveTabs(){
 return segment([['Agents','Agents'],['Bangboo','Bangboo'],['Drive Discs','Drive Discs']],agentKind,'openArchive($VALUE)');
}
function openArchive(kind){
 agentKind=kind;
 setTab('Agents');
 if(kind==='Drive Discs'&&sessionReady)native('discAction','refresh');
}
function resetDiscScanner(){
 discScan={};discReview='saved';discPending=false;discShown=DISC_BATCH;
 if($('#modal').open&&($('#modal-body .disc-transfer')||$('#compiler-sheet')))closeModal();
 if(agentKind==='Drive Discs')agentKind='Agents';
}
function discFreshness(){
 if(discScan.running)return 'Scanning On Thor';
 return discScan.updated?'Last Scan '+clockTime(discScan.updated)+' · '+age(discScan.updated):'On-Demand Scan';
}
function discRequest(action){
 if(action!=='stop'){
  if(!sessionReady||state.session!=='connected')return toast('Wait For Your Linked Game Session');
  if(discPending||discScan.running||routineStatus().running)return toast('A Routine Is Already Running');
  if(action==='export'&&!arr(discScan.discs).length)return toast('No Upgraded Discs To Export');
 }
 if(action==='scan'){
  discPending=true;
  discReview='saved';
 }
 if(!native('discAction',action)){discPending=false;return;}
 if(action==='scan')paintDiscs();
 else if($('#modal').open)closeModal();
}
function discUpdate(next){
 if(!next||(next.uid&&String(next.uid)!==String(state.uid)))return;
 discPending=false;
 // Progress events omit the inventory. Never replace a saved scan with a progress count.
 const saved=Array.isArray(next.discs)?next.discs.filter(d=>num(d?.level)>0):arr(discScan.discs);
 if(next.run!==discScan.run)discShown=DISC_BATCH;
 discScan={...next,discs:saved};
 if(typeof optimizerDataChanged==='function'&&!next.running)optimizerDataChanged();
 if($('#modal').open&&$('#compiler-sheet')?.dataset?.waiting==='true')compilerSheet();
 if(!discScan.running&&!arr(discScan.issues).length)discReview='saved';
 paintDiscs();
}
window.discUpdate=discUpdate;
function paintDiscs(){
 if(!sessionReady||tab!=='Agents'||agentKind!=='Drive Discs')return;
 const panel=$('#disc-content');
 if(!panel)return;
 // Keep the active Stop target stable while the observer sends progress.
 if(discScan.running&&$('#disc-progress'))$('#disc-progress').innerHTML=discProgress(discScan);
 else {selection=-1;panel.innerHTML=discContent();}
 updateTerminal();
}
function discChecked(s){return num(s.scanned)+num(s.skipped)+num(s.failed);}
function discTrack(s){
 const total=num(s.total),value=discChecked(s);
 return `<div class="disc-track ${total?'':'unknown'}" role="progressbar" aria-label="Discs Checked" ${total?`aria-valuenow="${Math.min(value,total)}" aria-valuemax="${total}"`:''}><i style="width:${total?Math.min(100,value/total*100):26}%"></i></div>`;
}
function discStatus(s){
 if(discScan.running)return discScan;
 if(s.action!=='discs'||!s.running)return {};
 return {...s,elapsed:s.elapsedMs,total:s.stageTotal,scanned:s.stageIndex,skipped:s.discSkipped,failed:s.discFailed};
}
function discMini(s){
 const d=discStatus(s);
 return `<div class="daily-live-head"><button class="daily-mini-open" onclick="openArchive('Drive Discs')">${dailyIcon('disc')}<span><small>Disc Scanner</small><b>${esc(d.step||'Reading Drive Discs')}</b></span></button>${dailyButton('Stop',"discRequest('stop')",'stop')}</div>
 ${discTrack(d)}
 <div class="daily-live-metrics"><span>${dailyClock(d.elapsed)} Elapsed</span><span>${num(d.scanned)} Upgraded</span><span>${num(d.failed)} Unreadable</span>${dailyControl(d)}</div>
 <p class="daily-live-message">${esc(d.message||'Hold L3 + R3 To Stop')}</p>`;
}
function discJacket(){
 return `<div class="disc-jacket" aria-hidden="true">${['Bunny in Wonderland','Thorned Rose','Feathered Fate'].map(set=>img(discCovers.get(set),'disc-cover')).join('')}</div>`;
}
function discProgress(s){
 return `<div class="disc-step">${esc(s.step||'Preparing Scanner')}</div>
 <div class="disc-count">${fmt(discChecked(s))}${s.total>0?` <small>/ ${fmt(s.total)}</small>`:''} <small>Checked</small></div>
 ${discTrack(s)}
 <div class="disc-metrics"><span>${num(s.scanned)} Upgraded</span><span>${num(s.skipped)} Skipped</span><span>${num(s.failed)} Unreadable</span></div>
 <p>${esc(s.message&&s.message!==s.step?s.message:'Scanning Level +1 And Above')}</p>
 <div class="disc-input"><span>${dailyClock(s.elapsed)} Elapsed</span>${dailyControl(s)}</div>`;
}
function discRunning(s){
 return `<div class="disc-hero scanning">${discJacket()}<div id="disc-progress">${discProgress(discStatus(s))}</div></div>
 <div class="disc-bar"><span>Hold L3 + R3 To Stop</span>${dailyButton('Stop Scan',"discRequest('stop')",'stop')}</div>`;
}
function discStart(){
 const busy=!!routineStatus().running;
 return `<div class="disc-hero">${discJacket()}
 <div class="disc-prompt"><h3>Upgraded Discs</h3><p>Start In The City · Controller Mode · English</p>
 ${dailyButton('Start Scan',"discRequest('scan')",'scan',true,busy)}
 <div class="disc-hint">${dailyIcon('controller')}${busy?'Wait For The Current Routine To Finish':'Automatic Navigation · Hold L3 + R3 To Stop'}</div></div></div>
 <div class="disc-bar"><div><h3>Disc Optimizer</h3><p>Scan your discs to compare builds on Thor.</p></div>${dailyButton('Optimize',"showOptimizer()",'disc',false,true)}</div>`;
}
function discSubstat(stat,rarity,priorities){
 const key=String(stat.key||''),suffix=/^(HP%|ATK%|DEF%|CRIT Rate|CRIT DMG)$/.test(key)&&!String(stat.value).includes('%')?'%':'';
 const label=esc(key==='Anomaly Proficiency'?'Anomaly Prof.':key.replace(/%$/,''));
 const value=`<b>${esc(stat.value)}${suffix}</b>`;
 if(!priorities)return `<span>${label} ${value}</span>`;
 const bonus=OptimizerGear.modifier(stat,rarity);
 const recommended=OptimizerGear.highlighted(stat,priorities);
 return `<span class="disc-stat"><span${recommended?' class="disc-priority"':''}>${label}</span>${bonus?' <strong>+'+bonus+'</strong>':''} ${value}</span>`;
}
function scannedDiscRow(d){
 const cover=discCovers.get(d.set),rank=String(d.rarity).toLowerCase();
 const priorities=d.forAgent?(catalog(d.forAgent).HighlightProps||[]):null;
 const mainPriority=priorities&&OptimizerGear.highlighted(d.main,priorities);
 return `<article class="disc-record${d.borrowed?' borrowed':''}${priorities?' agent-disc':''}">
 ${cover?img(cover,'disc-record-art'):dailyIcon('disc')}
 <div class="disc-name"><h3>${esc(d.set)}</h3><small>${uiAsset('rarity-'+rank+'-icon')}Slot ${num(d.slot)} · +${num(d.level)}${d.locked?uiAsset('icon-lock','disc-lock'):''}${d.location?' · '+esc(d.location):''}</small></div>
 <b class="disc-main${mainPriority?' disc-priority':''}">${esc(d.main)}</b><div class="disc-subs">${arr(d.subs).map(stat=>discSubstat(stat,d.rarity,priorities)).join('')}</div></article>`;
}
function discReviewTab(kind){
 discReview=kind;
 paintDiscs();
}
// Keep the initial review light even when the inventory has thousands of discs.
function revealDiscs(list){
 const rows=arr(discScan.discs);
 if(discReview!=='saved'||discShown>=rows.length||list.scrollHeight-list.clientHeight-list.scrollTop>200)return;
 const batch=rows.slice(discShown,discShown+DISC_BATCH);
 list.insertAdjacentHTML('beforeend',batch.map(scannedDiscRow).join(''));
 discShown+=batch.length;
}
function discResults(){
 const s=discScan,saved=arr(s.discs),issues=arr(s.issues),hasIssues=issues.length>0,partial=!s.complete,busy=!!routineStatus().running;
 const tabs=hasIssues?segment([['saved','Saved · '+saved.length],['issues','Issues · '+issues.length]],discReview,'discReviewTab($VALUE)'):`<h3>${saved.length} Saved</h3>`;
 const list=discReview==='issues'&&hasIssues?issues.map(issue=>`<div class="disc-issue">${esc(issue)}</div>`).join(''):saved.slice(0,discShown).map(scannedDiscRow).join('');
 return `<div class="disc-summary"><div class="${partial?'partial':''}"><h3>${partial?'Partial Scan':'Scan Complete'}</h3><p>${num(s.scanned)} Upgraded · ${num(s.skipped)} Skipped · ${num(s.failed)} Unreadable</p></div>
 ${dailyButton('Scan Again',"discRequest('scan')",'scan',false,busy)}</div>
 <div class="disc-review-tools">${tabs}<span>${s.updated?esc(when(s.updated)):''}</span></div>
 <div class="disc-records" onscroll="revealDiscs(this)">${list||'<p>No Upgraded Discs Found</p>'}</div>
 <div class="disc-actions with-compiler">${dailyButton(partial?'Export Partial JSON':'Export JSON','discTransfer()','download',false,busy||!saved.length)}${dailyButton('Compiler','compilerSheet()','external',false,busy||!saved.length)}${dailyButton('Optimize','showOptimizer()','disc',true,busy||!saved.length)}</div>`;
}
function compilerSheet(){
 if(discPending||discScan.running||routineStatus().running)return toast('Wait For The Current Routine');
 const loading=!Array.isArray(discScan.discs);
 const rows=arr(discScan.discs),max=rows.filter(d=>d.rarity==='S'&&Number(d.level)===15).length;
 const step=(n,name,note)=>`<div class="compiler-step"><b>${n}</b><div><h3>${name}</h3><p>${note}</p></div></div>`;
 modalAgent=null;
 dailyDialog('Compiler · Team Builds',`<div id="compiler-sheet" data-waiting="${loading}">
 <div class="compiler-summary">${discJacket()}<h3>${loading?'Loading Saved Discs':rows.length?(discScan.complete?'Saved Scan':'Partial Scan')+' · '+rows.length+' Discs':'No Saved Scan'}</h3>
 <strong>${max} S-Rank +15</strong><p>${rows.length?'Compiler scores maxed S-rank discs.':'Scan first in Agents → Drive Discs.'}</p></div>
 ${step(1,'Import Scan','Under ZOD File, choose a file and tap Use Scan. This replaces the selected Compiler bag.')}
 ${step(2,'Find A Team','Search for a recorded lineup. Use the local optimizer if your team is missing.')}
 ${step(3,'Sync Equipped Gear','After equipping in ZZZ, open each changed agent and tap Sync Gear.')}
 <p class="compiler-privacy">Online · Disc data only. Skip Enka UID to keep your showcase off public leaderboards.</p>
 <div class="compiler-buttons">${dailyButton('Save ZOD',"native('discAction','zod')",'download',false,!rows.length)}${dailyButton('Teams',"native('discAction','teams')",'route')}${dailyButton('Import Scan',"native('discAction','compiler')",'external',true,!rows.length)}</div>
 </div>`);
 if(loading)native('discAction','refresh');
}
function discContent(){
 const s=discScan,r=routineStatus();
 if(s.running||discPending||(r.action==='discs'&&r.running))return discRunning(r);
 const failure=['attention','stopped','interrupted'].includes(s.phase);
 const saved=s.discs?.length>0||['complete','partial'].includes(s.phase);
 const warning=s.returnWarning?`<div class="disc-warning" role="status">${esc(s.returnWarning)}</div>`:failure||(!saved&&s.message)?`<div class="disc-warning" role="status">${saved?'<b>Showing Previous Scan</b> · ':''}${esc(s.message||'Scan Interrupted')}</div>`:'';
 return warning+(saved?discResults():discStart());
}
function renderDiscScanner(){
 return `<section id="disc-scanner">${sectionHead('Disc Scanner','Drive Discs · Level +1 And Above',archiveTabs())}<div id="disc-content">${discContent()}</div></section>`;
}
function discTransfer(){
 const n=arr(discScan.discs).length;
 modalAgent=null;
 modal('Export JSON',`<div class="disc-transfer">
 <div class="disc-transfer-head">${dailyIcon('disc')}<div><h3>${discScan.complete?'Upgraded Discs':'Partial Scan'} · ${n}</h3><p>Only saved discs are included. Back up the destination database first.</p></div></div>
 <p>To import in Zenless Optimizer, choose <b>Settings → Upload → Open</b> and select your JSON file in Downloads.</p>
 <div class="disc-import-warning"><h3>Keep Your Other Discs</h3><p>Check for zero removals before choosing <b>Update Database</b>.</p><div><span>Delete items not in import</span><strong>OFF</strong></div><div><span>Detect Updates/Dupes</span><strong>ON</strong></div></div>
 <div class="disc-actions">${dailyButton('Back','closeModal()','back')}${dailyButton('Save To Downloads',"discRequest('export')",'download',true)}</div></div>`);
}
