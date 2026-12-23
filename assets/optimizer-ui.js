'use strict';
// All equipment and calculations stay in the companion. This file owns only
// the screens and their transient selections, never the optimizer's inputs.
const OPT_STATS=['ATK','CRIT Rate','CRIT DMG','HP','DEF','Impact','PEN Ratio','PEN','Anomaly Proficiency','Anomaly Mastery','Energy Regen','Energy / s','Sheer Force'];
const OPT_MAINS={
 4:['CRIT Rate','CRIT DMG','Anomaly Proficiency','ATK%','HP%','DEF%'],
 5:['ATK%','PEN Ratio','HP%','DEF%',...['Fire','Ice','Electric','Ether','Physical','Wind'].map(e=>e+' DMG Bonus')],
 6:['Impact','Energy Regen','Anomaly Mastery','ATK%','HP%','DEF%']
};
const OPT_TITLES={issues:'No Matching Build',borrow:'Review Borrowed Discs',plan:'Disc Optimizer',agent:'Choose Agent',team:'Teammates',goal:'Optimize For',sets:'Choose Disc Set',main:'Main Stats',minimum:'Minimum Stats',value:'Set Minimum',inventory:'Disc Filters',working:'Optimizing',build:'Ranked Builds',compare:'Compare Stats'};
let optPage='plan',optIndex=0,optReference=-1,optSlot=4,optSet=0,optStat='',optDigits='',optAll=false,optQuery='';
function showOptimizer(agentId=''){
 modalAgent=null;
 optPage='plan';optIndex=0;optReference=-1;
 dailyDialog(OPT_TITLES.plan,'<div id="optimizer"></div>');
 optimizerAction('open',agentId);
 paintOptimizer();
}
function optPageTo(page){
 optPage=page;selection=-1;optQuery='';
 paintOptimizer();
}
function optChoose(action,value,page='plan'){
 optPage=page;selection=-1;
 optimizerAction(action,value);
 paintOptimizer();
}
function optimizerBack(){
 if(!$('#modal').open||!$('#optimizer'))return false;
 if(optPage==='plan')return false;
 if(optPage==='working')optChoose('stop');
 else optPageTo(({value:'minimum',compare:'build',borrow:'build'})[optPage]||'plan');
 return true;
}
function optButton(label,code,icon='next',primary=false,disabled=false){
 return dailyButton(label,code,icon,primary,disabled);
}
function optFooter(right='',middle='',back='Back'){
 return `<div class="opt-foot">${optButton(back,'optimizerBack()','back')}<span>${middle}</span>${right}</div>`;
}
function optIcon(stat){
 const key={'ATK':'atk','HP':'hp','DEF':'def','PEN':'pen-value','Impact':'impact','CRIT Rate':'crit-rate','CRIT DMG':'crit-dmg','PEN Ratio':'pen-ratio','Anomaly Proficiency':'anomaly-proficiency','Anomaly Mastery':'anomaly-mastery','Energy Regen':'energy-regen','Energy / s':'energy-regen','Sheer Force':'sharp'}[String(stat).replace(/%$/,'')]||(/ DMG Bonus$/.test(stat)?stat.split(' ')[0].toLowerCase():'');
 return key?uiAsset('prop-'+key+'-icon','opt-glyph'):dailyIcon('disc');
}
function optNum(value,stat=''){
 if(value===undefined||value===null||!Number.isFinite(Number(value)))return '—';
 const pct=/^(CRIT Rate|CRIT DMG|PEN Ratio|Energy Regen|Daze Bonus)$|%$| DMG Bonus$/.test(stat);
 return Number(value).toLocaleString('en-US',{maximumFractionDigits:2})+(pct?'%':'');
}
function optFace(id,small=false){
 return img(agentProfileIcon(agentById(id)),small?'opt-avatar':'opt-sprite');
}
function optTarget(s){return arr(s.objectives).find(item=>item.key===s.objective);}
function optGoal(s){return optGoalTitle(optTarget(s));}
function optScope(s){return s.mode==='full'?'Full · All Candidates':'Quick · Up To 10 Per Slot';}
const GEAR_PROTECTION=[
 ['known','Never','Use this agent’s discs and discs with no known wearer.','No Borrowing'],
 ['verified','Unverified Only','Borrow only from agents without a verified build.','Keep Verified'],
 ['team','Even Verified','This can take discs from verified builds outside this team.','Can Borrow']
];
function optProtection(s){return GEAR_PROTECTION.find(([key])=>key===s.protection)||GEAR_PROTECTION[0];}
function optEstimate(s){return optTarget(s)?.experimental?'Experimental Hit Estimate':optTarget(s)?.group==='Stats'?'Stat Value':'Effect Estimate';}
function optAgentButton(id,selected=false,disabled=false){
 const a=agentById(id);
 return `<button class="agent-icon-button opt-agent ${selected?'active':''}" onclick="optPickAgent(${js(id)})" aria-pressed="${selected}" aria-label="${esc(nameOf(a))}" ${disabled?'disabled':''}>
 ${compactAgentIcon(a)}${selected?`<span class="agent-icon-check">${dailyIcon('check')}</span>`:''}</button>`;
}
function optTeamPreview(s){
 const mates=arr(s.mates);
 return `<button class="opt-squad" onclick="optOpenAgents('team')">${mates.length?mates.map(id=>optFace(id,true)).join(''):dailyIcon('route')}
 <span>${mates.length?'Teammates':'Add Teammates'}<small>${mates.length?mates.map(id=>esc(nameOf(agentById(id)))).join(' · '):'Optional'}</small></span>${dailyIcon('next')}</button>`;
}
function optSetButton(entry,i){
 const icon=discCovers.get(entry.name);
 return `<button class="opt-set" onclick="optSet=${i};optPageTo('sets')"><span>${entry.count} Pc.</span>${icon?img(icon,'opt-set-art'):dailyIcon('disc')}<b>${esc(entry.name||'Any Set')}</b>${dailyIcon('next')}</button>`;
}
function optMode(mode){
 const prior=arr(optimizerState().sets);
 const counts=mode==='flex'?[]:mode==='4+2'?[4,2]:[2,2,2];
 optChoose('sets',counts.map((count,i)=>({count,name:prior[i]?.name||''})));
}
function optTool(page,icon,label,value){
 return `<button class="opt-tool" onclick="optPageTo('${page}')">${icon}<span>${esc(label)}<small>${esc(value)}</small></span>${dailyIcon('next')}</button>`;
}
function optPlan(s){
 const sets=arr(s.sets),count=sets.length,main=Object.values(s.main||{}).filter(Boolean).length,min=Object.values(s.minimum||{}).filter(v=>num(v)>0).length;
 const agent=agentById(s.agentId),goal=optGoal(s),mode=count===3?'2+2+2':count===2?'4+2':'flex';
 const empty=!arr(discScan.discs).length&&!s.preparing,found=arr(s.results).length>0;
 const action=empty?optButton('View Scanner',"closeModal();openArchive('Drive Discs')",'scan',true):optButton(s.preparing?'Preparing':'Find Builds',"optChoose('run',null,'working')",'play',true,s.preparing||!s.agentId);
 const options=segment([['flex','Flexible'],['4+2','4 + 2'],['2+2+2','2 + 2 + 2']],mode,'optMode($VALUE)');
 const issue=s.error||(empty?'Scan upgraded discs to find builds.':'');
 return `<div class="opt-layout">
  <div class="opt-character">
   <button class="opt-hero" style="--tint:${catalog(s.agentId).Colors?.AccentExtra||'#b2b2bc'}" onclick="optOpenAgents('agent')" aria-label="Choose Agent">
    ${s.agentId?optFace(s.agentId):dailyIcon('controller')}<span class="opt-change">${s.agentId?'Change':'Select'} ${dailyIcon('next')}</span>
    <span class="opt-portrait-label"><span>${elementIcon(agent)}${specialtyIcon(agent)}</span><strong>${esc(s.agentName||'Choose Agent')}</strong></span>
   </button>${optTeamPreview(s)}
  </div>
  <div class="opt-plan">
   <button class="opt-goal" onclick="optSwitchGoal('suggested')" ${s.preparing?'disabled':''}>${optGoalIcon(optTarget(s))}<span><small>Optimize For${s.preparing?'':s.defaultObjective===s.objective?' · <em class="opt-advice">Recommended</em>':' · Change Goal'}</small><b>${esc(s.preparing?'Loading Targets…':goal)}</b></span>${dailyIcon('next')}</button>
   <div class="opt-mode"><h3>Disc Sets</h3>${options}</div>
   ${count?`<div class="opt-set-rows">${sets.map(optSetButton).join('')}</div>`:`<div class="opt-flex">${discJacket()}<span><strong>Any Combination</strong><small>All Set Combinations Allowed</small></span></div>`}
  </div>
 </div>
 <div class="opt-tools">
 ${optTool('main',optIcon('CRIT Rate'),'Main Stats',main?`${main} ${main===1?"Slot":"Slots"} Filtered`:'Slots 4 – 6')}
 ${optTool('minimum',optIcon('ATK'),'Minimum Stats',min?`${min} Active`:'No Minimums')}
 ${optTool('inventory',dailyIcon('disc'),'Disc Filters',`${optProtection(s)[3]} · ${num(s.available)} Discs`)}
 </div>
 ${s.diagnosis?`<button class="opt-context opt-explain" onclick="optPageTo('issues')"><b>${esc(s.diagnosis.title)}</b> View Details ${dailyIcon('next')}</button>`:
 `<div class="opt-context ${issue||s.protection==='team'?'warning':''}" role="status">${issue?esc(issue):`${s.protection==='team'?'<b>Can Borrow Verified Discs</b> · ':''}${!discScan.complete&&arr(discScan.discs).length?'<b>Partial Scan</b> · ':''}${esc(s.gearText||s.message||'Using Saved Discs On This Thor')}`}</div>`}
 <div class="opt-foot"><span><b>${optScope(s)}</b><br>${optEstimate(s)} · Equip In ZZZ</span>${found?optButton('Last Builds',"optPageTo('build')",'disc'):''}${action}</div>`;
}
function optOpenAgents(page){
 optAll=!ownedAgents().length;
 optPageTo(page);
}
function optPickAgent(id){
 const s=optimizerState();
 if(optPage==='agent')return optChoose('agent',id);
 const mates=arr(s.mates);
 if(!mates.includes(id)&&mates.length===2)return;
 optChoose('mates',mates.includes(id)?mates.filter(k=>k!==id):[...mates,id],'team');
}
function optRoster(s){
 const team=optPage==='team';
 const ids=optAll?Object.keys(CATALOG.avatars):ownedAgents().map(aid);
 const agents=ids.filter(id=>OptimizerGear.agentKey(id)&&(!team||id!==s.agentId)).map(id=>({id,name:nameOf(agentById(id))})).filter(x=>x.name.toLowerCase().includes(optQuery.trim().toLowerCase())).sort((a,b)=>a.name.localeCompare(b.name));
 return agents.map(({id})=>optAgentButton(id,team?arr(s.mates).includes(id):id===s.agentId,team&&arr(s.mates).length===2&&!s.mates.includes(id))).join('')||'<div class="opt-empty">No Matching Agents</div>';
}
function optSearch(query){
 optQuery=query;
 $('.opt-roster').innerHTML=optRoster(optimizerState());
}
function optAgents(s){
 const team=optPage==='team',mates=arr(s.mates);
 const right=team?(mates.length?optButton('Clear',"optChoose('mates',[],'team')",'scan'):'')+optButton('Done',"optPageTo('plan')",'check',true):'';
 const desc=team?(mates.length?mates.map(id=>esc(nameOf(agentById(id)))).join(' · ')+(mates.length===2?' · Full':''):'Select Up To Two Teammates'):'';
 return `<div class="opt-roster-tools"><input placeholder="Search Agents" aria-label="Search Agents" value="${esc(optQuery)}" oninput="optSearch(this.value)">${segment([['owned','Owned'],['all','All Agents']],optAll?'all':'owned',"optAll=$VALUE==='all';paintOptimizer()")}</div>
 <div class="opt-scroll opt-roster agent-icon-grid">${optRoster(s)}</div>${optFooter(right,desc)}`;
}
function optSets(s){
 const options=new Map();
 for(const d of arr(discScan.discs)){
  if(!options.has(d.set))options.set(d.set,new Set());
  options.get(d.set).add(d.slot);
 }
 const selected=arr(s.sets)[optSet]||{},names=['',...[...options.keys()].sort()];
 const rows=names.map(name=>{
  const slots=options.get(name)?.size||0,eligible=s.setCounts?.[OptimizerGear.setKey(name)]??0,used=!!name&&arr(s.sets).some((r,i)=>i!==optSet&&r.name===name),disabled=used||!!name&&slots<selected.count;
  const icon=discCovers.get(name);
  return `<button class="opt-option ${selected.name===name?'active':''}" ${disabled?'disabled':''} onclick="optPickSet(${js(name)})">${icon?img(icon,'opt-set-art'):dailyIcon('disc')}<span>${esc(name||'Any Set')}<small>${!name?'Choose Automatically':used?'Already Selected':`${eligible} Slots Fit · ${slots} Scanned`}</small></span></button>`;
 }).join('');
 return `<div class="opt-scroll opt-sets">${rows}</div>${optFooter('',`${num(selected.count)} Pieces Required`)}`;
}
function optPickSet(name){
 const sets=arr(optimizerState().sets).map((entry,i)=>i===optSet?{...entry,name}:entry);
 optChoose('sets',sets);
}
function optMain(s){
 const mains=s.main||{},choices=['',...OPT_MAINS[optSlot]];
 return `<div class="opt-slots">${[4,5,6].map(slot=>`<button class="${optSlot===slot?'active':''}" onclick="optSlot=${slot};paintOptimizer()">Slot ${slot}<small>${esc(mains[slot]||'Any Main Stat')}</small></button>`).join('')}</div>
 <div class="opt-scroll opt-grid">${choices.map(stat=>`<button class="opt-option ${(mains[optSlot]||'')===stat?'active':''}" onclick="optPickMain(${js(stat)})">${optIcon(stat)}<span>${esc(stat||'Any Main Stat')}</span></button>`).join('')}</div>
 ${optFooter(optButton('Done',"optPageTo('plan')",'check',true),optButton('Clear All',"optChoose('main',{},'main')",'scan'))}`;
}
function optPickMain(stat){
 const next={...optimizerState().main};
 if(stat)next[optSlot]=stat;
 else delete next[optSlot];
 optChoose('main',next,'main');
}
function optMinimum(s){
 const available=arr(s.objectives).filter(o=>o.group==='Stats').map(o=>o.label);
 const labels=[...new Set([...OPT_STATS.filter(k=>available.includes(k)),...available,...Object.keys(s.minimum||{})])];
 const rows=labels.map(stat=>{
  const value=s.minimum?.[stat];
  return `<button class="opt-option ${value?'active':''}" onclick="optEditMinimum(${js(stat)})">${optIcon(stat)}<span>${esc(stat)}</span><b>${value?optNum(value,stat):'—'}</b></button>`;
 }).join('');
 return `<div class="opt-scroll opt-grid">${rows}</div>
 ${optFooter(optButton('Done',"optPageTo('plan')",'check',true),optButton('Clear All',"optChoose('minimum',{},'minimum')",'scan'))}`;
}
function optEditMinimum(stat){
 optStat=stat;
 optDigits=String(optimizerState().minimum?.[stat]||'');
 optPageTo('value');
}
function optNumber(key){
 if(key==='clear')optDigits='';
 else if(key==='erase')optDigits=optDigits.slice(0,-1);
 else if(/^[0-9]{0,6}(\.[0-9]{0,2})?$/.test(optDigits+key))optDigits+=key;
 $('#opt-number').textContent=optDigits||'0';
}
function optApplyMinimum(){
 const next={...optimizerState().minimum};
 if(num(optDigits)>0)next[optStat]=num(optDigits);
 else delete next[optStat];
 optChoose('minimum',next,'minimum');
}
function optValue(s){
 const current=s.baseline?.stats?.[optStat],unit=optNum(0,optStat).includes('%')?'%':'';
 return `<div class="opt-value"><div class="opt-amount">${optIcon(optStat)}<h3>${esc(optStat)}</h3><strong><span id="opt-number">${esc(optDigits||'0')}</span>${unit}</strong>
 <small>${current!==undefined?'Current · '+optNum(current,optStat):'Enter A Minimum'}</small>
 ${optButton('Clear',"optNumber('clear')",'scan')}</div>
 <div class="opt-keypad">${['7','8','9','4','5','6','1','2','3','.','0','erase'].map(key=>`<button onclick="optNumber('${key}')" aria-label="${key==='erase'?'Delete Digit':key}">${key==='erase'?dailyIcon('back'):key}</button>`).join('')}</div></div>
 ${optFooter(optButton('Apply','optApplyMinimum()','check',true),'Zero Removes The Minimum')}`;
}
function optInventory(s){
 const [mode,,description]=optProtection(s);
 const teammates=arr(s.mates).map(id=>nameOf(agentById(id)));
 const names=arr(s.verifiedNames).filter(n=>!teammates.includes(n));
 const listed=names.slice(0,3).join(', ')+(names.length>3?' +'+(names.length-3):'');
 const saved=listed?(mode==='team'?'Can Borrow From ':'Keep ')+listed:'No Other Verified Builds';
 const team=teammates.length?'Keep '+teammates.join(' + '):'No Teammates Selected';
 const rows=[
  ['excludeLocked','Skip Locked Discs','Uses the lock status from your scan'],
  ['excludeTrash','Skip Discarded Discs','Excludes pieces marked for dismantling']
 ];
 return `<div class="opt-filter-list opt-scroll">
 <div class="opt-search-mode"><h3>Search Mode</h3>${segment([['quick','Quick'],['full','Full']],s.mode||'quick',"optChoose('mode',$VALUE,'inventory')")}</div>
 <p>${s.mode==='full'?'Check every eligible combination. Large searches can take minutes.':'Start with up to 10 discs per slot. Small searches retry in Full if needed.'}</p>
 <div class="opt-protection"><h3>Borrow Discs</h3>${segment(GEAR_PROTECTION,mode,"optChoose('protection',$VALUE,'inventory')")}</div>
 <div class="opt-borrow-copy ${mode==='team'?'caution':''}"><p>${description}</p>
 <span>${esc(team)}</span><span>${esc(saved)}</span></div>
 <h3>Minimum Disc Level</h3>
 ${segment([1,3,6,9,12,15].map(level=>[String(level),'+'+level]),String(s.levelMin||1),"optChoose('levelMin',Number($VALUE),'inventory')")}
 ${rows.map(([key,label,sub])=>`<button class="opt-filter" aria-pressed="${!!s[key]}" onclick="optChoose('${key}',${!s[key]},'inventory')"><span>${label}<small>${sub}</small></span><i>${s[key]?dailyIcon('check'):''}</i></button>`).join('')}</div>
 ${optFooter(optButton('Done',"optPageTo('plan')",'check',true),`${num(s.protectedCount)} Reserved · ${num(s.available)} Candidates`)}`;
}
function optProgress(s){
 const pct=Math.min(100,Math.max(0,Math.round(num(s.progress)*100)));
 return `<h3>${esc(s.agentName)}</h3>
 <p>${esc(optGoal(s))}</p><strong>${pct}%</strong>
 <div class="disc-track" role="progressbar" aria-valuenow="${pct}" aria-label="Build Search"><i style="width:${pct}%"></i></div>
 <p>${esc(s.message||'Checking Disc Combinations')}</p>`;
}
function optWorking(s){
 return `<div class="opt-working">${optFace(s.agentId)}<div id="opt-progress">${optProgress(s)}</div></div>
 <div class="opt-foot"><span>${optScope(s)}<br>${optEstimate(s)}</span>${optButton('Cancel',"optChoose('stop')",'stop')}</div>`;
}
function optRank(index){
 optIndex=index;
 if(index===optReference)optReference=optimizerState().baseline?-1:(index?0:1);
 paintOptimizer();
}
function optScore(s,value){
 const target=arr(s.objectives).find(item=>item.key===s.objective);
 return optNum(value,target?.label);
}
function optHeader(s,b){
 const count=arr(s.results).length;
 const target=optGoal(s),other=optPage==='compare'?s.results[optReference]||s.baseline:s.baseline;
 const delta=Number(b.score)-Number(other?.score);
 const change=other&&Number.isFinite(delta)?`<em class="${delta<0?'minus':'plus'}">${delta>0?'+':''}${optScore(s,delta)}</em>`:'';
 return `<div class="opt-result-head">${optFace(s.agentId,true)}<div><small>${esc(s.agentName)} · ${esc(target)}</small><span><b>${optScore(s,b.score)}</b>${change}</span></div>
 ${segment(Array.from({length:count},(_,i)=>[String(i),'#'+(i+1)]),String(optIndex),'optRank(Number($VALUE))')}</div>`;
}
function optDiscRow(d,forAgent){
 const owner=d.borrowed?'From '+d.owner:d.owner;
 return scannedDiscRow({...d,forAgent,location:owner||(Number.isInteger(d.index)?'#'+(d.index+1):'')});
}
function optBuild(s){
 const b=s.results[optIndex],borrow=b.discs.some(d=>d.borrowed);
 return `${optHeader(s,b)}
 <div class="opt-scroll opt-discs">${arr(b.discs).slice().sort((a,b)=>a.slot-b.slot).map(d=>optDiscRow(d,s.agentId)).join('')}</div>
 ${optFooter(optButton('Compare Stats',"optPageTo('compare')",'next',true),borrow?optButton('Review Discs',"optPageTo('borrow')",'next'):optButton('Track Build','trackBuild()','disc'),'Setup')}`;
}
function optCompare(s){
 if(!s.baseline&&!s.results[optReference])optReference=s.results.findIndex((_,i)=>i!==optIndex);
 const b=s.results[optIndex],other=s.results[optReference]||s.baseline;
 const choices=s.results.map((_,i)=>[String(i),'#'+(i+1)]).filter(([key])=>num(key)!==optIndex);
 if(s.baseline)choices.unshift(['-1','Current']);
 const stats=Object.keys(b.stats||{});
 const rows=stats.map(key=>{
  const value=b.stats[key],prev=other?.stats?.[key],diff=Number(value)-Number(prev);
  return `<div class="opt-stat"><span>${optIcon(key)}${esc(key)}</span><span>${optNum(prev,key)}</span><b>${optNum(value,key)}</b><span class="${diff<0?'minus':diff>0?'plus':''}">${Number.isFinite(diff)&&Math.abs(diff)>=.005?(diff>0?'+':'')+optNum(diff,key):'—'}</span></div>`;
 }).join('');
 return `${optHeader(s,b)}
 <div class="opt-compare"><h3>${choices.length?'Compare With':'Build Stats'}</h3>${choices.length?segment(choices,String(optReference),'optReference=Number($VALUE);paintOptimizer()'):''}</div>
 <div class="opt-stat labels"><span>Stat</span><span>${other?(optReference<0?'Current':'#'+(optReference+1)):'—'}</span><span>#${optIndex+1}</span><span>Change</span></div>
 <div class="opt-scroll">${rows}</div>${optFooter('',`${optScope(s)} · ${optEstimate(s)}`,'View Discs')}`;
}
function paintOptimizer(){
 const el=$('#optimizer');
 if(!el||!$('#modal').open)return;
 const s=optimizerState(),count=arr(s.results).length;
 if(s.running&&$('#opt-progress')){$('#opt-progress').innerHTML=optProgress(s);return;}
 if(s.running)optPage='working';
 else if(optPage==='working'){
  optIndex=0;optReference=s.baseline||count<2?-1:1;
  optPage=count?'build':s.diagnosis?'issues':'plan';
 }
 if(optPage==='issues'&&!s.diagnosis)optPage='plan';
 if(['compare','build','borrow'].includes(optPage)&&!s.results?.[optIndex])optPage='plan';
 const renderPage={issues:optIssues,borrow:optBorrow,plan:optPlan,goal:optObjective,agent:optAgents,team:optAgents,sets:optSets,main:optMain,minimum:optMinimum,value:optValue,inventory:optInventory,working:optWorking,build:optBuild,compare:optCompare}[optPage];
 const same=el.dataset.page===optPage,scroll=same?$('.opt-scroll')?.scrollTop:0;
 const highlighted=el.querySelector?.('.selected');
 const previous=highlighted?[...el.querySelectorAll('button,input')].indexOf(highlighted):-1;
 $('#modal-title').textContent=OPT_TITLES[optPage];
 el.dataset.page=optPage;
 el.innerHTML=renderPage(s);
 if(scroll)$('.opt-scroll')?.scrollTo?.(0,scroll);
 // Preserve D-pad focus when a filter, teammate or ranking redraws the panel.
 if(previous>=0){
  const prior=same&&el.querySelectorAll('button,input')[previous];
  const target=prior&&!prior.disabled?prior:el.querySelector('button:not(:disabled)');
  if(target){
   selection=focusables().indexOf(target);
   target.classList.add('selected');
   target.scrollIntoView({block:'nearest'});
  }
 }
}
function optApplyAlternative(){
 const a=optimizerState().diagnosis?.alternative;
 if(a)optChoose(a.key,a.value);
}
function optIssues(s){
 const d=s.diagnosis,alt=d.alternative;
 const rows=d.rows.map(row=>{
  const icon=discCovers.get(row.set);
  return `<div class="opt-reason">${icon?img(icon,'opt-set-art'):dailyIcon('disc')}
   <span><b>${esc(row.title)}</b><small>${esc(row.stat)}</small></span><strong>${esc(row.detail)}</strong></div>`;
 }).join('');
 return `<div class="opt-report opt-scroll">
  <h3>${esc(d.title)}</h3><p>${esc(d.summary)}</p>
  <div class="opt-coverage">${arr(s.counts).map((n,i)=>`<div class="${n?'':'blocked'}">Slot ${i+1}<b>${n} ${n===1?'Disc':'Discs'}</b></div>`).join('')}</div>
  ${rows}
  ${alt?`<p class="opt-hint">${esc(alt.note)} Borrowing settings stay the same.</p>`:''}
  ${discScan.complete?'':'<small>Partial scan. Unscanned discs are not included.</small>'}
 </div>
 ${optFooter(optButton('Disc Filters',"optPageTo('inventory')",'disc')+
 (alt?optButton(alt.label,'optApplyAlternative()','check',true):optButton(d.stats?'Minimum Stats':'Main Stats',d.stats?"optPageTo('minimum')":"optPageTo('main')",'next',true)),'','Setup')}`;
}
function optBorrow(s){
 const rows=arr(s.results[optIndex].discs).filter(d=>d.borrowed);
 return `<div class="opt-report opt-scroll"><h3>Discs Used by Other Agents</h3>
 <p>Tracking saves the plan. Equipping it in ZZZ would take these discs from their current builds.</p>
 ${rows.map(d=>`<div class="opt-reason">${img(discCovers.get(d.set),'opt-set-art')||dailyIcon('disc')}<span><b>${esc(d.set)}</b><small>Slot ${d.slot} · ${esc(d.main)}</small></span><strong>${esc(d.owner)}${d.verifiedOwner?' · Verified':''}</strong></div>`).join('')}
 </div>${optFooter(optButton('Disc Filters',"optPageTo('inventory')",'disc')+optButton('Track Anyway','trackBuild()','check',true),'','Back')}`;
}
