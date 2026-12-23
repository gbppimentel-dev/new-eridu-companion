let dailyPlan={coffee:true,draw:true,store:true,battery:true,reserve:true,target:'dennies',stage:'',category:'Basic Material',farmOnly:false},dailyPage=0,dailyPickPage=0;
const DAILY_TARGETS=[['dennies','Dennies'],['agent-xp','Agent XP'],['engine-xp','W-Engine XP'],['plating','Plating Agents'],['promotion','Agent Promotion · Current Preset'],['engine-promotion','W-Engine Modification · Current Preset'],['skills','Agent Skills · Current Preset'],['discs','Drive Discs'],['expert','Expert Challenge']];
function dailyIcon(name){const paths={download:'M12 3v12 M7 10l5 5 5-5 M4 15v5h16v-5',external:'M13 4h7v7 M20 4 9 15 M10 5H4v15h15v-6',play:'M9 5l10 7-10 7z',stop:'M6 6h12v12H6z',bell:'M6 16h12l-2-3V9a4 4 0 0 0-8 0v4z M10 20h4',gift:'M4 10h16v10H4z M3 6h18v4H3z M12 6v14 M12 6C4 6 7 0 10 3z M12 6c8 0 5-6 2-3z',disc:'M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0 M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0',controller:'M7 7h10l4 9c1 4-3 5-5 1H8c-2 4-6 3-5-1z M5 12h6 M8 9v6 M16 11h.1 M18 14h.1',check:'M5 12l4 4L19 6',back:'M15 5l-7 7 7 7',next:'M9 5l7 7-7 7',route:'M6 5a2 2 0 1 0 0 .1 M18 19a2 2 0 1 0 0 .1 M8 5h7a4 4 0 0 1 0 8H9a4 4 0 0 0 0 8h7',mail:'M3 5h18v14H3z M3 5l9 8 9-8',news:'M4 4h16v16H4z M8 8h8 M8 12h8 M8 16h5',scan:'M8 3H3v5 M16 3h5v5 M3 16v5h5 M21 16v5h-5 M7 12h10'};return `<svg class="daily-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="${paths[name]||paths.check}"/></svg>`;}
function dailyButton(label,action,icon='play',primary=false,disabled=false){return `<button class="daily-action ${primary?'primary':''}" onclick="${action}" ${disabled?'disabled':''}>${dailyIcon(icon)}<span>${esc(label)}</span></button>`;}
function dailyDialog(title,body){modal(title,body);$('#modal').classList?.add('daily-dialog');}
function routineStatus(){const s=gameObservation.automation||{};return s.running&&Date.now()-num(s.at)>10000?{...s,running:false,state:'interrupted',message:s.action==='arcade'?'Snake Duel Interrupted · Check The Game':'Routine Interrupted'}:s;}
function dailyClock(ms){const seconds=Math.max(0,Math.ceil(num(ms)/1000)),h=Math.floor(seconds/3600),m=Math.floor(seconds%3600/60);return h?`${h}h ${m}m`:`${m}m ${seconds%60}s`;}
function dailyNumbers(){const p=data('notes')?.energy?.progress||{},batch=dailyPlan.target==='discs'?60:dailyPlan.target==='expert'?40:100,known=p.current!==undefined,charge=num(p.current),coffee=!dailyPlan.farmOnly&&gameObservation.dailyHistory?.errandsAvailable!==false&&dailyPlan.coffee&&!gameObservation.dailyHistory?.verifiedTasks?.coffee?80:0,total=charge+coffee;return {batch,known,charge,coffee,runs:Math.floor(total/batch)+(dailyPlan.reserve&&total%batch?1:0)};}
function dailyForecast(){const x=dailyNumbers();return `<div class="daily-forecast"><span>Last Recorded Battery<strong>${x.known?x.charge:'—'}</strong></span><span>Per Run<strong>${x.batch}</strong></span><span>Planned Battles<strong>${x.known&&dailyPlan.battery?'~'+x.runs:'—'}</strong></span></div><p class="daily-caption">${x.coffee?'+80 From Coffee · ':''}Final Balance Verified In Game</p>`;}
function dailyHistoryCard(){const h=gameObservation.dailyHistory||{},last=num(h.lastTriggeredAt);return `<div class="daily-history"><span>Last Trigger<strong>${last?esc(new Date(last).toLocaleString([], {month:'short',day:'numeric',hour:'numeric',minute:'2-digit'})):'Not Run Yet'}</strong><small>${num(h.lastDurationMs)&&h.lastState!=='running'?`${h.lastState==='complete'?'Completed In':'Stopped After'} ${dailyClock(h.lastDurationMs)}`:'4 AM Reset'}</small></span><span><span id="daily-availability-label">${h.errandsAvailable===false?'Daily Errands Reset In':'Daily Errands'}</span><strong id="daily-availability">${h.errandsAvailable===false?dailyClock(num(h.nextResetAt)-Date.now()):'Available Now'}</strong><small>Battery Farming Available Anytime</small></span></div>`;}
function dailyToggle(key,value){dailyPlan[key]=value;saveDailyPlan();showDailyPlan();}
const DAILY_DISC_SETS={
 'attendant and bodyguard':[34300,34400],
 'swiftspine and splitclaw':[34100,34200],'tower and cannon':[31000,31500],
 'pilot and the rebel mech':[33900,34000],'dragon taming chariot':[33700,33800],
 'deceits and bulwarks':[33500,33600],'iron law and outlaws':[33300,33400],
 'words and weapons':[33100,33200],'gunslinger vs guardian':[32900,33000],
 'monster duet':[32700,32800],'hunter and beast':[31800,31900],
 'sharp fang and blunt axe':[32500,31300],'madman and follower':[31100,32200],
 'hunter and hound':[31200,32400],'fist and gun':[31400,32600],
 'monster and weirdo':[31600,32300]
};
// Keep stage artwork available even when the bundled optimizer predates a set.
const DAILY_STAGE_ART={
 34300:{Name:'Monument of the Star',Icon:'/ui/zzz/SuitMonumentoftheStar.png'},
 34400:{Name:'Bloodwing Nocturne',Icon:'/ui/zzz/SuitBloodwingNocturne.png'}
};
// Match display names only. Preserve the original OCR string for navigation.
function dailyStageKey(stage){
 const key=String(stage||'').toLowerCase().replace(/&/g,'and').replace(/[^a-z0-9]/g,'').replace('biunt','blunt');
 return Object.keys(DAILY_DISC_SETS).find(name=>name.replace(/ /g,'')===key);
}
function dailyDiscSets(stage){
 const ids=DAILY_DISC_SETS[dailyStageKey(stage)];
 if(!ids)return [];
 const sets=ids.map(id=>CATALOG.equipments.Suits[id]||DAILY_STAGE_ART[id]);
 return sets.every(set=>set?.Icon&&set.Name)?sets:[];
}
function dailyDiscArt(stage){const sets=dailyDiscSets(stage);return sets.length?`<div class="daily-disc-pair">${sets.map(x=>img(x.Icon,'daily-disc-art')).join('')}</div>`:dailyIcon('disc');}
function dailyStageIdentity(stage){
 const known=dailyStageKey(stage);
 if(known)return known;
 const key=String(stage||'').toLowerCase().replace(/&/g,'and').replace(/[^a-z0-9]/g,'').replace('biunt','blunt');
 if(key.length<6||key.length>48||Object.keys(DAILY_DISC_SETS).some(n=>n.replace(/ /g,'').includes(key)||key.includes(n.replace(/ /g,''))))return '';
 return key;
}
function validDailyStage(){
 if(!dailyPlan.battery)return true;
 if(dailyPlan.target==='expert')return !!dailyPlan.stage;
 if(dailyPlan.target!=='discs')return true;
 const wanted=dailyStageIdentity(dailyPlan.stage);
 return !!wanted&&arr(gameObservation.farmStages).some(x=>x.category==='Area Patrol'&&dailyStageIdentity(x.name)===wanted);
}
function dailyStageName(stage){return (dailyStageKey(stage)||String(stage||'')).replace(/\b[a-z]/g,c=>c.toUpperCase());}
function showDailyPlan(page=dailyPage){
 if(routineStatus().running)return;
 dailyPage=page;dailyPlan={...dailyPlan,...local.options?.dailyPlan};delete dailyPlan.temple;const done=gameObservation.dailyHistory?.errandsAvailable===false;
 const steps=`<div class="daily-plan-steps"><button class="${!page?'current':''}" onclick="showDailyPlan(0)"><i>01</i> Daily Errands</button>${dailyIcon('next')}<button class="${page?'current':''}" onclick="showDailyPlan(1)"><i>02</i> Battery Farming</button></div>`;
 const tasks=[['coffee','Coffee','80 Battery','battery-icon-pc'],['draw','Daily Draw','Scratch Card Or Surprise Box','task-scratch'],['store','Video Store','Open For Business','task-store']];
 const route=`<div class="daily-route-mode">${done?'<span>Daily Errands Complete · Farm Only Until Reset</span>':segment([['routine','Full Routine'],['farm','Farm Only']],dailyPlan.farmOnly?'farm':'routine',"dailyPlan.farmOnly=$VALUE==='farm';saveDailyPlan();showDailyPlan(0)")}</div><div class="daily-checks daily-errand-list ${done||dailyPlan.farmOnly?'route-skipped':''}">${tasks.map(([k,label,sub,icon])=>{const verified=!!gameObservation.dailyHistory?.verifiedTasks?.[k];return `<label>${uiAsset(icon)}<span>${label}<small>${sub}</small></span><em>${verified?'Done':done||dailyPlan.farmOnly?'Skipped':dailyPlan[k]?'Included':'Skipped'}</em><input type="checkbox" aria-label="${label}" ${dailyPlan[k]?'checked':''} ${done||dailyPlan.farmOnly?'disabled':''} onchange="dailyToggle('${k}',this.checked)"></label>`;}).join('')}</div><div class="daily-claim-rule">${dailyIcon('gift')}<span><b>Daily Rewards · Always Included</b><small>Checked Before Farming And After The Last Battle</small></span>${dailyIcon('check')}</div>`;
 const angels=['1491','1501','1511'].map(id=>img(agentProfileIcon(agentById(id)),'farm-portrait')).join('');
 const target=DAILY_TARGETS.find(x=>x[0]===dailyPlan.target)?.[1]?.split(' · ')[0]||'Choose Target';
 const stage=['discs','expert'].includes(dailyPlan.target)?`<div class="farm-choice"><span>${dailyPlan.target==='discs'?'Disc Sets':'Challenge'}</span>${dailyPicker('stage',dailyPlan.stage?dailyStageName(dailyPlan.stage):'Choose Stage')}</div>`:'';
 const farm=`<div class="daily-farm-switch">
  <label><input type="checkbox" aria-label="Spend Available Battery" ${dailyPlan.battery?'checked':''} onchange="dailyToggle('battery',this.checked)">${uiAsset('battery-icon-pc')} Spend Available Battery</label>
  <span class="farm-angels" aria-label="Angels Of Delusion · Sunna, Aria, Nangong Yu">Angels Of Delusion<span>${angels}</span></span>
 </div>
 <div class="farm-choice"><span>Farm For</span>${dailyPicker('target',target)}</div>${stage}
 ${['promotion','engine-promotion','skills'].includes(dailyPlan.target)?'<p class="daily-caption">Uses Your Saved In-Game Training Preset</p>':''}
 ${dailyForecast()}
 <label class="daily-reserve"><input type="checkbox" ${dailyPlan.reserve?'checked':''} onchange="dailyToggle('reserve',this.checked)"><span>Finish The Last Run<small>One Backup Top-Up · Only The Missing Battery</small></span><b>${dailyNumbers().batch} / Run</b></label>
 <p class="daily-caption resource-rule">No Polychrome Refreshes · No Ether Batteries · No Auto Combat Tickets</p>`;
 const needsStage=!validDailyStage();
 const footer=`<div class="daily-plan-footer"><span>${dailyPage?'Hold L3 + R3 To Stop':'Errands Reset At 4 AM · Asia'}</span>${dailyPage?dailyButton(needsStage?'Choose Stage':dailyPlan.farmOnly||done?'Start Farming':'Start Routine',needsStage?"dailyPick('stage')":"dailyRequest('start')",needsStage?'next':'play',true):dailyButton('Next: Farming','showDailyPlan(1)','next',true)}</div>`;
 dailyDialog('Do Dailies',`<div class="daily-plan-sheet">${dailyHistoryCard()}${steps}<div class="daily-plan-page">${dailyPage?farm:route}</div>${footer}</div>`);
}
function explainStageRefresh(){dailyDialog('Update Stage List',`<div class="daily-alert-sheet"><div class="daily-alert-hero">${dailyIcon('scan')}<div><h3>Read Stages From ZZZ</h3><p>The Companion Opens Your Handbook And Reads Available Disc And Expert Stages Using Controller Inputs.</p></div></div><p class="quiet-copy">Use This If A Stage Is Missing After A Game Update. It Does Not Start Battles Or Spend Battery. Tap Stop Or Hold L3 + R3 For One Second To Cancel.</p><div class="daily-plan-footer">${dailyButton('Back',"dailyPick('stage')",'back')}${dailyButton('Read Stage List',"dailyRequest('scan')",'scan',true)}</div></div>`);}
function dailyPick(kind,page=0){dailyPickPage=page;const stage=kind==='stage',items=stage?arr(gameObservation.farmStages).filter(x=>dailyPlan.target==='discs'?x.category==='Area Patrol':x.category==='Expert Challenge').map(x=>[x.name,dailyStageName(x.name)]):DAILY_TARGETS,size=5,pages=Math.max(1,Math.ceil(items.length/size));dailyPickPage=Math.max(0,Math.min(page,pages-1));
 dailyDialog(stage?(dailyPlan.target==='discs'?'Choose Disc Sets':'Choose Challenge'):'Farm For',`<div class="daily-pick-sheet"><p class="daily-caption">${stage?dailyPlan.target==='discs'?'Choose The Disc Sets You Want To Farm · 60 Battery Per Run':'Angels Of Delusion · 40 Battery Per Run':'Choose Your Reward · Angels Of Delusion'}</p><div class="daily-pick-list ${stage?'stage-picks':'target-picks'}">${items.slice(dailyPickPage*size,(dailyPickPage+1)*size).map(([value,label])=>{const current=(stage?dailyPlan.stage:dailyPlan.target)===value,[title,sub]=label.split(' · '),sets=stage&&dailyPlan.target==='discs'?dailyDiscSets(value):[];return `<button class="${current?'current':''}" onclick="dailyPickValue('${kind}',${js(value)})">${sets.length?dailyDiscArt(value):dailyIcon(stage||value==='discs'?'disc':value==='dennies'?'gift':'route')}<span>${esc(sets.length?sets.map(x=>loc(x.Name)).join(' + '):title)}<small>${esc(sets.length?title:sub|| (stage?(dailyPlan.target==='discs'?'Area Patrol':'Expert Challenge'):value==='discs'?'60 Battery Per Run':value==='expert'?'40 Battery Per Run':'100 Battery Per Run'))}</small></span>${current?dailyIcon('check'):dailyIcon('next')}</button>`;}).join('')||'<div class="daily-empty-stages">No Saved Stages Yet<p>Read The In-Game List Once To Populate This Page.</p></div>'}</div><div class="daily-pager">${dailyButton('Previous',`dailyPick('${kind}',${dailyPickPage-1})`,'back',false,dailyPickPage===0)}<span>${dailyPickPage+1} / ${pages}</span>${dailyButton('Next',`dailyPick('${kind}',${dailyPickPage+1})`,'next',false,dailyPickPage>=pages-1)}</div><div class="daily-plan-footer">${dailyButton('Back','showDailyPlan(1)','back')}${stage?dailyButton('Update Stage List',"explainStageRefresh()",'scan'):''}</div></div>`);
}
function dailyPickValue(kind,value){if(kind==='stage'){
 if(dailyPlan.target==='discs'&&!dailyStageIdentity(value)){toast('Unrecognized Disc Stage · Update Stage List');return;}
 dailyPlan.stage=value;
}else if(dailyPlan.target!==value){dailyPlan.target=value;dailyPlan.stage='';}saveDailyPlan();showDailyPlan(1);}
function dailyPicker(kind,label){const sets=kind==='stage'&&dailyPlan.target==='discs'?dailyDiscSets(dailyPlan.stage):[];return `<button class="daily-picker ${sets.length?'with-discs':''}" onclick="dailyPick('${kind}')">${sets.length?dailyDiscArt(dailyPlan.stage):dailyIcon(kind==='stage'||dailyPlan.target==='discs'?'disc':'route')}<span>${esc(sets.length?sets.map(x=>loc(x.Name)).join(' + '):label)}${sets.length?`<small>${esc(label)}</small>`:''}</span>${dailyIcon('next')}</button>`;}
function saveDailyPlan(){delete dailyPlan.temple;dailyPlan.category=dailyPlan.target==='discs'?'Area Patrol':dailyPlan.target==='expert'?'Expert Challenge':'Basic Material';local.options={...local.options,dailyPlan:{...dailyPlan}};save();}
function dailyRequest(action){if(['start','scan'].includes(action)){if(!sessionReady||state.session!=='connected'){toast('Wait For Your Linked Game Session');return;}if(action==='start'){if((dailyPlan.farmOnly||gameObservation.dailyHistory?.errandsAvailable===false)&&!dailyPlan.battery){toast('Select Battery Farming Or Full Routine');return;}if(!validDailyStage()){dailyPage=1;showDailyPlan(1);toast('Choose A Listed Farming Stage First');return;}saveDailyPlan();}}native('daily',action,JSON.stringify(dailyPlan));if(['start','scan'].includes(action))closeModal();}
function dailyMetrics(s){const index=num(s.stageIndex),total=num(s.stageTotal),elapsed=num(s.startedAt)?Math.max(0,Date.now()-num(s.startedAt)):0,estimate=num(s.estimatedDurationMs),remaining=Math.max(0,estimate-elapsed),fraction=/farming|final batch/i.test(s.step||'')&&num(s.estimatedBattles)?Math.min(.95,num(s.battles)/num(s.estimatedBattles)):0;return {index,total,elapsed,estimate,remaining,percent:total?Math.min(99,Math.floor((index+fraction)/total*100)):0};}
function recentCombatInput(s){
 const age=Date.now()-num(s.inputAt);
 return !!s.inputAction&&age>=0&&age<1800;
}
function dailyControl(s){
 const key=String(s.input||''),active=/^(A|B|X|Y|L1|R1|L2|R2|L3|R3|START|SELECT|UP|DOWN|LEFT|RIGHT|FORWARD)$/.test(key)&&Date.now()-num(s.inputAt)<1800;
 const name=key==='FORWARD'?'Left Stick Up':key;
 const verb=recentCombatInput(s)?(num(s.inputHoldMs)>=500?'Hold ':'Tap '):'Last Input ';
 return `<span class="daily-control ${active?'active':''}">${active?`<img src="controls/${key==='FORWARD'?'UP':key}.svg" alt="${name}">`:dailyIcon('controller')}<span>${active?verb+esc(name):'Controller Inputs'}</span></span>`;
}
function dailyActionMessage(s){
 // Frame polling may replace a short input with a generic status before the next UI update.
 if(recentCombatInput(s)&&(s.message===s.step||s.message==='Reading Your Squad And Combat Prompts'))return s.inputAction;
 return s.message||'Preparing Your Route';
}
let dailyRunPaint='',dailyRunNotice='';
function dailyMini(s){if(s.action==='discs')return discMini(s);const m=dailyMetrics(s);return `<div class="daily-live-head"><div class="daily-mini-open">${dailyIcon('route')}<span><small>${s.state==='waiting'?'Waiting For The Game':'Automation Running'}</small><b>${esc(s.step||'Checking Your Session')}</b></span></div>${dailyButton('Stop',"dailyRequest('stop')",'stop')}</div><div class="daily-progress-track" role="progressbar" aria-label="Automation Progress" aria-valuenow="${m.percent}" aria-valuemin="0" aria-valuemax="100"><i style="width:${m.percent}%"></i></div><div class="daily-live-metrics"><span>${dailyClock(m.elapsed)} Elapsed</span><span>${m.estimate?(m.remaining?'~'+dailyClock(m.remaining)+' Left':'Estimate Updating'):'Estimating'}</span><span>${m.index}/${m.total||'—'} · ${m.percent}%</span>${dailyControl(s)}</div><p class="daily-live-message">${esc(dailyActionMessage(s))}${num(s.battles)?` · ${num(s.battles)} ${num(s.battles)===1?'Battle':'Battles'}${s.action==='weekly'?' · '+num(s.weeklyRemaining)+' Free Rewards Left':' · '+num(s.batterySpent)+' Battery'}`:''}</p>`;}
function updateDailyRun(){
 const available=$('#daily-availability'),label=$('#daily-availability-label'),h=gameObservation.dailyHistory||{};
 if(available){
  available.textContent=h.errandsAvailable===false?dailyClock(num(h.nextResetAt)-Date.now()):'Available Now';
  if(label)label.textContent=h.errandsAvailable===false?'Daily Errands Reset In':'Daily Errands';
 }
 const s=routineStatus(),banner=$('#daily-active');
 if(!banner)return;
 banner.hidden=!s.running||(s.action==='discs'&&sessionReady&&tab==='Agents'&&agentKind==='Drive Discs');
 const was=document.body?.classList?.contains?.('daily-running');
 const sig=JSON.stringify([s.id,s.action,s.running,s.state,s.step,s.message,s.battles,s.batterySpent,s.stageIndex,
  s.rounds,s.roundsDone,s.pickups,s.scoreRun,s.arcadeScore,s.arcadeLength,s.input,s.inputAt,s.inputAction,Math.floor(Date.now()/1000)]);
 if(sig===dailyRunPaint)return;
 dailyRunPaint=sig;
 document.body?.classList?.toggle('daily-running',!!s.running);
 if(s.running&&s.action==='arcade')paintArcade(banner,s);
 else banner.innerHTML=s.running?dailyMini(s):'';
 if(was!==!!s.running&&typeof render==='function'&&sessionReady&&!$('#modal').open)render();
 const notice=[s.id,s.state,s.message].join('|');
 if(!s.running&&notice!==dailyRunNotice&&['attention','stopped','complete','interrupted'].includes(s.state)&&s.message){
  dailyRunNotice=notice;
  if(s.action==='arcade'&&s.arcadeAccount&&s.arcadeAccount!==state.uid)return;
  if(s.action==='arcade'&&s.state==='complete'&&s.scoreRun){
   rememberArcadeScore(s);
   const {score,length}=arcadeScoreTally(s);
   toast(`Snake Duel · Est. Score ${score} · Peak Length ${length}`);
  }else if(s.action==='arcade'&&s.state==='complete'&&s.rounds){
   const {rounds,done,items}=arcadeTally(s);
   toast(`Snake Duel · ${done}/${rounds} Finished · Est. Items ${items}`);
  }else toast(s.message);
 }
}
