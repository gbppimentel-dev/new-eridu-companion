'use strict';
// A pinned recommendation survives re-sorting Storage and recalculating the
// optimizer. Only the account's real equipment can verify a pending build.
let gearPending=null,gearNotice=null,gearSequence=0;
function gearTarget(id){return local.discTargets?.[id];}
function gearOwned(id){return ownedAgents().some(a=>aid(a)===String(id));}
function gearMatch(id,target=gearTarget(id)){
 const detail=arr(data('agent:'+id)?.avatar_list).find(a=>aid(a)===id);
 const empty={count:0,slots:new Set(),known:false};
 if(!target||!detail||!arr(detail.skills).length)return empty;
 const current=OptimizerGear.build({sections:{roster:{data:{avatar_list:[detail]}},['agent:'+id]:section('agent:'+id)},catalog:CATALOG}).agents[0];
 if(!current||current.source!=='HoYoLAB')return empty;
 const slots=new Set(current.equipped.filter(d=>target.signatures[d.slotKey]===OptimizerGear.signature(d)).map(d=>Number(d.slotKey)));
 return {count:slots.size,slots,known:true};
}
function makeGearTarget(discs,goal,at=Date.now()){
 const rows=arr(discs).map(({set,slot,main,level,rarity,subs,locked})=>({set,slot,main,level,rarity,subs,locked})).sort((a,b)=>a.slot-b.slot);
 const normalized=OptimizerGear.build({catalog:CATALOG,discs:rows}).discs;
 if(rows.length!==6||new Set(normalized.map(d=>d.slotKey)).size!==6)return null;
 return {rows,signatures:Object.fromEntries(normalized.map(d=>[d.slotKey,OptimizerGear.signature(d)])),goal,at,verified:0};
}
function trackBuild(){
 const s=optimizerState(),id=s.agentId;
 if(gearPending)return toast('Wait For Gear Sync');
 const target=makeGearTarget(s.results[optIndex]?.discs,optGoal(s));
 if(!target)return toast('Check Your Disc Scan');
 const targets=local.discTargets||(local.discTargets={});
 const prior=targets[id];
 if(prior?.verified&&JSON.stringify(prior.signatures)===JSON.stringify(target.signatures))target.verified=prior.verified;
 targets[id]=target;
 if(!save()){
  if(prior)targets[id]=prior;else delete targets[id];
  return toast('Local History Full · Target Not Saved');
 }
 gearNotice=null;optimizerClosed();showTracked(id);
}
function gearConflicts(id){
 return OptimizerGear.trackedConflicts(local.discTargets,id,typeof discScan==='undefined'?[]:discScan.discs);
}
function gearLabel(id,match,conflicts=gearConflicts(id)){
 if(gearPending?.id===id)return 'Checking HoYoLAB…';
 const target=gearTarget(id);
 if(conflicts.size){
  const names=[...new Set(conflicts.values())].map(other=>nameOf(agentById(other)));
  return match.count+'/6 Matched · Shared With '+names.join(', ');
 }
 if(gearNotice?.id===id&&gearNotice.at===section('agent:'+id).at)return gearNotice.message;
 if(!target)return section('agent:'+id).at?'Last Sync · '+when(section('agent:'+id).at):'Sync Equipped Discs And W-Engine';
 if(target.verified&&match.count===6)return 'Verified · 6/6 Matched · '+when(target.verified);
 if(!gearOwned(id))return 'Preview · Sync After Unlocking This Agent';
 return match.known?match.count+'/6 Matched · Equip In ZZZ, Then Check Gear':'Equip In ZZZ, Then Check Gear';
}
function gearBar(id){
 const target=gearTarget(id);
 const tools=`<div class="gear-tools">${dailyButton('Compiler','compilerSheet()','external')}${OptimizerGear.agentKey(id)?dailyButton('Optimize Discs',`showOptimizer(${js(id)})`,'disc'):'<small>Local Formulas Unavailable</small>'}</div>`;
 if(!target&&!gearOwned(id))return tools;
 const match=gearMatch(id),verified=target?.verified&&match.count===6,conflicts=gearConflicts(id);
 return `<div class="gear-strip"><span><b>${target?'Tracked Build':'Equipped Gear'}</b><small class="${conflicts.size?'gear-conflict':verified?'gear-good':''}">${esc(gearLabel(id,match,conflicts))}</small></span>
 ${target?button('View Build',`showTracked(${js(id)})`):''}
 ${dailyButton(target?'Check Gear':'Sync Gear',`syncGear(${js(id)})`,'scan',true,!!gearPending||!gearOwned(id))}</div>${tools}`;
}
function showTracked(id){
 if(!gearTarget(id))return;
 modalAgent=null;
 dailyDialog('Tracked Build','<div id="tracked-build" data-agent="'+esc(id)+'"></div>');
 paintGear(id);
}
function paintGear(id){
 if(!$('#modal').open)return;
 if(modalAgent===id){renderAgentModal();return;}
 const view=$('#tracked-build'),t=gearTarget(id);
 if(!view||view.dataset.agent!==id||!t)return;
 const match=gearMatch(id);
 const conflicts=gearConflicts(id);
 const rows=t.rows.map(d=>{
  const slot=Number(d.slot),ok=match.slots.has(slot),owner=conflicts.get(slot);
  const piece={...d,forAgent:id,location:owner?nameOf(agentById(owner)):''};
  return `<div class="tracked-slot ${owner?'conflict':ok?'gear-match':''}"><i>${owner?'!':ok?dailyIcon('check'):esc(d.slot)}</i>${scannedDiscRow(piece)}</div>`;
 }).join('');
 const note=gearLabel(id,match,conflicts);
 view.innerHTML=`<div class="tracked-title">${optFace(id,true)}<div><h3>${esc(nameOf(agentById(id)))} · ${esc(t.goal)}</h3><small>${esc(note)}</small></div></div>
 <div class="tracked-rows opt-scroll">${rows}</div>
 <div class="tracked-actions">${dailyButton('Agent',`openAgent(${js(id)})`,'back')}${dailyButton('Untrack',`untrackBuild(${js(id)})`,'stop',false,!!gearPending)}${dailyButton(gearPending?.id===id?'Checking':'Check Gear',`syncGear(${js(id)})`,'scan',true,!!gearPending||!gearOwned(id))}</div>`;
}
function untrackBuild(id){
 if(gearPending||!gearTarget(id))return;
 delete local.discTargets[id];gearNotice=null;save();openAgent(id);
}
function resetGearCheck(){
 if(gearPending)clearTimeout(gearPending.timer);
 gearPending=null;gearNotice=null;
 if($('#tracked-build')?.dataset?.agent&&$('#modal').open)closeModal();
}
function syncGear(id){
 if(gearPending)return;
 if(!connected()||!sessionReady||!gearOwned(id))return toast('Connect Your Linked Agent First');
 const job={id,uid:String(state.uid),token:'gear-'+Date.now()+'-'+(++gearSequence)};
 gearPending=job;gearNotice=null;
 job.timer=setTimeout(()=>finishGear(job,'Sync Timed Out · Try Again'),25000);
 paintGear(id);
 if(!native('refreshGear',id,job.token))finishGear(job,'Gear Check Unavailable');
}
function finishGear(job,message){
 if(job!==gearPending)return;
 clearTimeout(job.timer);gearPending=null;
 if(job.uid!==String(state.uid))return;
 gearNotice={id:job.id,message,at:section('agent:'+job.id).at};
 paintGear(job.id);
 if(!$('#modal').open)toast(message);
}
function recordGear(id,at){
 const a=normalized(fullAgent(id));
 if(a.id!==id||a.level===undefined||a.source!=='HoYoLAB')return false;
 // Keep the small comparison fields, excluding portraits, skill descriptions
 // and duplicated API payloads from a long optimization session.
 const build={id,level:a.level,rank:a.rank,weapon:a.weapon?{name:weaponName(a.weapon),level:a.weapon.level,star:a.weapon.star}:null,
  properties:a.properties.map(({property_id,property_name,base,final})=>({property_id,property_name,base,final})),
  discs:a.discs.map(d=>({id:d.id,name:d.name,equipment_type:d.equipment_type,level:d.level,rarity:d.rarity,
   properties:arr(d.properties).map(({property_id,base,level})=>({property_id,base,level})),main_properties:arr(d.main_properties).map(({property_id,base})=>({property_id,base}))}))};
 const history=local.snapshots[id]||[];
 if(JSON.stringify(history.at(-1)?.build)===JSON.stringify(build))return true;
 local.snapshots[id]=[...history,{at,build}].slice(-30);
 if(!localPayload().value){local.snapshots[id]=history;return false;}
 return true;
}
window.gearRefresh=function(event){
 const job=gearPending;
 if(!job||event.requestId!==job.token||String(event.agentId)!==job.id||String(event.uid)!==job.uid||job.uid!==String(state.uid)||event.status==='loading')return;
 const id=job.id,sec=section('agent:'+id);
 if(event.status!=='ready'||!event.at||sec.state!=='ready'||event.at!==sec.at||aid(sec.data?.avatar_list?.[0])!==id){
  return finishGear(job,event.message||'Waiting For Updated Gear · Try Again');
 }
 if(typeof optimizerDataChanged==='function')optimizerDataChanged();
 const target=gearTarget(id);
 if(target){
  const {count}=gearMatch(id);
  if(count!==6){
   target.verified=0;save();
   return finishGear(job,count+'/6 Matched · HoYoLAB May Lag · Check Again');
  }
  target.verified=event.at;
 }
 const saved=recordGear(id,event.at);
 save();
 finishGear(job,(target?'Verified · 6/6 Matched':'Gear Synced')+(saved?' · Saved In History':' · History Full'));
};
