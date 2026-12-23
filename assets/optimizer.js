'use strict';

// Only normalized game values reach the offline calculator. The inventory and
// account caches remain owned by the scanner and existing account bridge.
const buildSearch = (() => {
  const keys = ['mode','objective','main','minimum','sets','levelMin','excludeLocked','excludeTrash','protection','mates'];
  const protectionMode = value => value==='verified' || value==='team' ? value : 'known';
  const finalLabels = {impact:'Impact',anomMas:'Anomaly Mastery',enerRegen:'Energy / s',sheerForce:'Sheer Force',dazeInc_:'Daze Bonus'};
  const defaults = () => ({mode:'quick',agentId:'', agentName:'', objective:'', objectives:[], main:{}, minimum:{}, sets:[],
    levelMin:1, excludeLocked:false, excludeTrash:true, protection:'known', mates:[], available:0, protectedCount:0,
    diagnosis:null, counts:[], setCounts:{}, verifiedNames:[], running:false, preparing:false, progress:0, message:'', gearText:'', error:'', results:[], baseline:null});
  let ui=defaults(), active=false, loaded=false, account='', request=0, lastSignature='';
  let channel, frame, queued, timer, pending, lastPaint=0;
  let gear, agent, team=[], pool=[], known=new Map(), protectedIds=new Map(), verifiedIds=new Map();
  const requested = new Set();
  function paint() {
    if (active && typeof paintOptimizer==='function') paintOptimizer();
  }
  function resetHost() {
    clearTimeout(timer);
    request++;
    queued=null;
    loaded=false;
    if(channel) { channel.close(); channel=null; }
    if(frame) { frame.remove(); frame=null; }
  }
  function error(message) {
    resetHost();
    ui.running=false;
    ui.preparing=false;
    ui.diagnosis=null;
    ui.error=message;
    ui.message='';
    paint();
  }
  function send(type,extra={}) {
    const id=++request;
    queued={id,type,agent,team,objective:ui.objective,...extra};
    clearTimeout(timer);
    timer=setTimeout(()=>{
      if(request===id) error(!channel?'Optimizer screen did not load.':!loaded?'Optimizer channel unavailable.':
        type==='run'?'Search timed out. Try setting main stats or a higher disc level.':'Local calculator did not respond.');
    },type==='run'?180000:12000);
    if (loaded) { channel.postMessage(queued); queued=null; return; }
    if(frame)return;
    const host=document.createElement('iframe');
    frame=host;
    host.hidden=true;
    host.title='Offline Calculation';
    host.setAttribute('sandbox','allow-scripts allow-same-origin');
    host.onload=()=>{
      if(frame!==host)return;
      const pipe=new MessageChannel();
      channel=pipe.port1;
      channel.onmessage=event=>{if(frame===host && active) receiveWorker(event.data);};
      // Both pages have opaque local origins. Transfer the private channel to
      // this exact packaged child window, never broadcast any account object.
      host.contentWindow.postMessage('optimizer-port','*',[pipe.port2]);
    };
    host.onerror=()=>{if(host===frame)error('Could not load the offline calculator.');};
    host.src='optimizer-host.html';
    document.body.appendChild(host);
  }
  function statsFor(stats) {
    const out={};
    for(const [key,value] of Object.entries(stats||{})) {
      const name=finalLabels[key]||OptimizerGear.statName(key);
      if(name && Number.isFinite(value))out[name]=value;
    }
    return out;
  }
  function decode(build,current=false) {
    if(!build || !Number.isFinite(build.score))return null;
    if(current && (!agent.ready || agent.unreadable || !agent.equipped.length))return null;
    const pieces={}, discs=[], chosen=[];
    const ids=Array.isArray(build.ids)?build.ids:[];
    for(const id of ids) {
      const d=known.get(id);
      if(!d || (!current && !pool.includes(d)))continue;
      const raw=discScan.discs?.[d.index];
      if(!raw)continue;
      const owner=d.location && gear.agents.find(a=>a.key===d.location);
      chosen.push(d);
      const claim=verifiedIds.get(d.id);
      discs.push({...raw,index:d.index,location:'',owner:claim?.name||(owner?nameOf(agentById(owner.id)):''),
        borrowed:!!claim||!!(owner&&owner.key!==agent.key),verifiedOwner:claim?.name||''});
      pieces[raw.set]=(pieces[raw.set]||0)+1;
    }
    if(!current && (discs.length!==6 || new Set(discs.map(d=>d.slot)).size!==6 || !OptimizerChecks.layout(chosen,ui.sets)))return null;
    return {score:build.score,stats:statsFor(build.stats),discs:discs.sort((a,b)=>a.slot-b.slot),sets:pieces};
  }
  function receiveWorker(response) {
    if(!active || !response || account!==String(state.uid))return;
    if(response.type==='online'){
      loaded=true;
      if(queued)channel.postMessage(queued);
      queued=null;
      return;
    }
    if(response.id!=null && response.id!==request)return;
    if(response.type==='error')return error(response.message||'Local calculation failed.');
    if(response.type==='progress') {
      // Full searches can legitimately run for minutes. Time out only a silent worker.
      clearTimeout(timer);
      const id=request;
      timer=setTimeout(()=>{if(request===id)error('Search stalled. Try tighter filters or Quick.');},180000);
      const n=Number(response.total), left=Number(response.remaining);
      ui.progress=n>0 && Number.isFinite(left)?Math.max(0,Math.min(1,1-left/n)):0;
      ui.message=n>0?fmt(Math.max(0,n-left))+' / '+fmt(n)+' Combinations':'Searching Disc Combinations';
      if(Date.now()-lastPaint>160){lastPaint=Date.now();paint();}
      return;
    }
    clearTimeout(timer);
    // An ownership change can arrive before the debounced refresh fires.
    // Validate the current pool before showing or caching any worker output.
    if((response.type==='ready' || response.type==='result') && refresh())return;
    if(response.type==='ready'){
      ui.preparing=false;
      ui.defaultObjective=response.defaultObjective;
      ui.objectives=arr(response.objectives).map(o=>({...o,label:finalLabels[o.key]||OptimizerGear.statName(o.key)||o.label}));
      if(!ui.objectives.some(o=>o.key===ui.objective))
        ui.objective=response.defaultObjective||ui.objectives[0]?.key||'atk';
      ui.baseline=decode(response.current,true);
      const last=local.discOptimizer?.last;
      if(!ui.results.length && last && last.key===resultKey(response.version))
        ui.results=arr(last.builds).slice(0,5).map(b=>decode(b)).filter(Boolean);
      ui.message='';
    } else if(response.type==='result'){
      ui.running=false;
      ui.progress=1;
      ui.results=arr(response.builds).map(b=>decode(b)).filter(Boolean);
      ui.baseline=decode(response.current,true);
      ui.error='';
      ui.message='';
      if(!ui.results.length){
        if(arr(response.builds).length)return error('Results no longer match the selected discs. Search again.');
        if(response.shortlisted||Object.keys(ui.minimum).length)
          return noMatch({...OptimizerChecks.minimum(response.shortfall,finalLabels,response.shortlisted),stats:true});
        return error('Six slots fit, but this goal produced no score. Try a different goal.');
      }
      if(ui.results.length && local.discOptimizer && discScan.updated) {
        // The private preferences belong to this account. Reuse only the IDs
        // and numbers, never another copy of the player's full disc list.
        local.discOptimizer.last={key:resultKey(response.version),builds:response.builds.slice(0,5)};
        save();
      }
    }
    paint();
  }

  function preview(id) {
    const key=OptimizerGear.agentKey(id);
    return key && {id,key,level:60,promotion:5,mindscape:0,core:6,potential:0,source:'Preview',ready:false,
      skills:{basic:12,special:12,dodge:12,assist:12,chain:12},equipped:[],weapon:null};
  }
  function member(id) {
    const saved=gear.agents.find(a=>a.id===id);
    if(saved && !saved.ready && connected() && !requested.has(id)) {
      requested.add(id);
      if(section('agent:'+id).state!=='loading')native('agent',id);
    }
    return saved||preview(id);
  }
  function filterPool() {
    const targets=local.discTargets||{};
    const reservations=OptimizerGear.reservations(gear,targets,agent.id,new Set(team.map(m=>m.key)),ui.protection);
    protectedIds=reservations.held;
    verifiedIds=reservations.verified;
    ui.verifiedNames=Object.keys(targets).filter(id=>id!==agent.id&&targets[id]?.verified).map(id=>nameOf(agentById(id)));
    ui.protectedCount=protectedIds.size;
    const filtered=OptimizerChecks.filter(gear.discs,protectedIds,ui);
    pool=filtered.pool;
    ui.counts=filtered.counts;
    ui.setCounts=filtered.setCounts;
    ui.available=pool.length;
  }
  function noMatch(report) {
    ui.diagnosis=report;
    ui.error=report.title;
    ui.running=false;
    ui.results=[];
    paint();
  }
  function loadGear() {
    gear=OptimizerGear.build({catalog:CATALOG,sections:state.sections,discs:discScan.discs||[]});
    gear.updated=discScan.updated;
    known=new Map(gear.discs.map(d=>[d.id,d]));
    agent=member(ui.agentId);
    if(!agent)return false;
    team=ui.mates.map(member).filter(Boolean);
    ui.agentName=nameOf(agentById(ui.agentId));
    const previewMembers=[agent,...team].filter(m=>!m.ready);
    const weapon=agent.weapon?.name||agent.weapon?.key?.replace(/([a-z])([A-Z])/g,'$1 $2');
    ui.gearText=previewMembers.length
      ? 'Preview · '+previewMembers.map(a=>nameOf(agentById(a.id))).join(', ')+' · Missing Gear Uses Base Stats'
      : 'Lv. '+agent.level+' · '+(weapon||'No W-Engine')+' · '+agent.matched+'/6 Matched';
    filterPool();
    return true;
  }
  function fingerprint() {
    return JSON.stringify([gear.updated,gear.discs.map(d=>d.location),[...protectedIds].map(([n,o])=>[n,o.id,o.reason]),agent,team]);
  }
  function resultKey(engineVersion) {
    return JSON.stringify([1,engineVersion,lastSignature,...keys.map(k=>ui[k])]);
  }
  function refresh(force=false) {
    if(!active || account!==String(state.uid))return;
    if(!loadGear()){error('Choose a supported agent.');return true;}
    const signature=fingerprint();
    if(!force && signature===lastSignature)return;
    const interrupted=ui.running;
    if(interrupted){resetHost();ui.running=false;ui.progress=0;ui.message='';}
    if(signature!==lastSignature)ui.results=[];
    lastSignature=signature;
    ui.baseline=null;
    ui.preparing=true;
    ui.diagnosis=null;
    ui.error=interrupted?'Gear Changed · Find Builds Again':'';
    send('prepare');
    paint();
    return true;
  }
  function changed() {
    if(!active)return;
    clearTimeout(pending);
    pending=setTimeout(()=>refresh(false),100);
  }
  function remember() {
    if(!active || !ui.agentId || account!==String(state.uid))return;
    const saved=local.discOptimizer||(local.discOptimizer={plans:{}});
    saved.agentId=ui.agentId;
    saved.plans[ui.agentId]=Object.fromEntries(keys.map(k=>[k,ui[k]]));
    save();
  }
  function choose(id) {
    const prior=local.discOptimizer?.plans?.[id]||{};
    ui=defaults();
    ui.agentId=id;
    for(const k of keys)if(Object.hasOwn(prior,k))ui[k]=prior[k];
    ui.protection=Object.hasOwn(prior,'protection') ? protectionMode(prior.protection)
      : prior.excludeEquipped===false ? 'team' : 'known';
    if(Object.hasOwn(prior,'excludeEquipped')){
      prior.protection=ui.protection;
      delete prior.excludeEquipped;
      save();
    }
    ui.mates=[...new Set(arr(ui.mates).filter(x=>x!==id && OptimizerGear.agentKey(x)))].slice(0,2);
    refresh(true);
  }
  function run() {
    if(ui.preparing || ui.running)return;
    if(routineStatus().running || discScan.running)return error('Wait for the current routine to finish.');
    if(!loadGear())return error('Choose a supported agent.');
    if(fingerprint()!==lastSignature){refresh(true);return;}
    const sets={};
    for(const entry of ui.sets){
      if(!entry.name)continue;
      const key=OptimizerGear.setKey(entry.name);
      if(!key||sets[key])return error('Choose distinct disc sets.');
      sets[key]=entry.count;
    }
    ui.diagnosis=null;
    const report=OptimizerChecks.diagnose(gear.discs,protectedIds,ui,pool,discScan.discs);
    if(report)return noMatch(report);
    const minimum={};
    for(const [label,value] of Object.entries(ui.minimum)){
      const k=Object.keys(finalLabels).find(k=>finalLabels[k]===label)||OptimizerGear.statKey(label);
      if(!k || !Number.isFinite(value) || value<0)return error('Check the minimum for '+label+'.');
      minimum[k]=value;
    }
    ui.error='';
    ui.message='Searching Disc Combinations';
    ui.running=true;
    ui.startedAt=Date.now();
    ui.progress=0;
    ui.results=[];
    remember();
    send('run',{mode:ui.mode,discs:pool,limit:5,sets,pattern:ui.sets.map(x=>x.count),minimum});
    paint();
  }
  function close() {
    if(!active)return;
    active=false;
    clearTimeout(pending);
    ui.preparing=ui.running=false;
    resetHost();
  }
  function reset() {
    if(active)closeModal();
    close();
    ui=defaults();
    gear=null;agent=null;team=[];pool=[];known.clear();protectedIds.clear();verifiedIds.clear();requested.clear();
    account='';lastSignature='';
  }
  function action(action,value) {
    if(action==='open') {
      if(active)close();
      active=true;
      account=String(state.uid);
      requested.clear();
      const id=[value,local.discOptimizer?.agentId,modalAgent,...liveAgents().map(aid),'1611',...ownedAgents().map(aid)]
        .filter(Boolean).map(String).find(id=>OptimizerGear.agentKey(id) && (value===id||ownedAgents().some(a=>aid(a)===id)));
      if(!Array.isArray(discScan.discs))native('discAction','refresh');
      choose(id||'1611');
      return;
    }
    if(!active || account!==String(state.uid))return;
    if(action==='stop'){
      resetHost();ui.preparing=ui.running=false;ui.message='';ui.error='';paint();return;
    }
    if(ui.running)return;
    if(action==='run')return run();
    if(action==='agent'){
      choose(String(value));remember();return;
    }
    if(!keys.includes(action))return;
    ui[action]=action==='protection'?protectionMode(value):value;
    ui.diagnosis=null;ui.error='';ui.results=[];ui.progress=0;
    remember();
    if(action==='mates' || action==='objective')refresh(true);
    else {
      filterPool();
      // Protection changes eligibility only. The prepared agent and current
      // baseline still apply, so the first Find Builds tap can run immediately.
      if(action==='protection')lastSignature=fingerprint();
      paint();
    }
  }
  return {get:()=>ui,action,changed,close,reset};
})();
function optimizerState(){return buildSearch.get();}
function optimizerAction(action,value){buildSearch.action(action,value);}
function optimizerClosed(){buildSearch.close();}
function optimizerDataChanged(){buildSearch.changed();}
function optimizerAccountChanged(){buildSearch.reset();}
