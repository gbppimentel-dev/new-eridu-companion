'use strict';
// Evaluate set/slot feasibility separately from the numerical worker. Distinct
// sets must occupy disjoint slots, even when each has enough pieces by itself.
const OptimizerChecks=(()=>{
 const slots=[1,2,3,4,5,6], full=63, bit=n=>1<<(n-1);
 const count=mask=>slots.filter(n=>mask&bit(n)).length;
 const masks={2:[],4:[]};
 for(let m=1;m<=full;m++)masks[count(m)]?.push(m);
 function layout(pool,sets) {
  const have=new Map();
  let covered=0;
  for(const d of pool){
   const flag=bit(d.slotKey);
   covered|=flag;
   have.set(d.setKey,(have.get(d.setKey)||0)|flag);
  }
  if(covered!==full)return false;
  if(!sets.length)return true;
  // Pinned groups go first so that a wildcard cannot take their set.
  const wanted=sets.map(g=>({key:OptimizerGear.setKey(g.name),n:g.count})).sort((a,b)=>!!b.key-!!a.key);
  const used=new Set();
  function visit(i,taken){
   if(i===wanted.length)return true;
   const {key,n}=wanted[i];
   for(const [set,mask] of have){
    if(used.has(set)||(key&&key!==set))continue;
    for(const m of masks[n]||[]){
     if((taken&m)||(m&mask)!==m)continue;
     used.add(set);
     if(visit(i+1,taken|m))return true;
     used.delete(set);
    }
   }
   return false;
  }
  return visit(0,0);
 }
 function pinned(sets){
  return sets.every(g=>g.name)&&sets.reduce((n,g)=>n+g.count,0)===6;
 }
 function filter(discs,held,ui){
  const allowed=pinned(ui.sets)?new Set(ui.sets.map(g=>OptimizerGear.setKey(g.name))):null;
  const pool=[],counts=slots.map(()=>0),setCounts={},setSlots=new Map();
  for(const d of discs){
   if(held.has(d.id)||d.level<ui.levelMin||ui.excludeLocked&&d.lock||ui.excludeTrash&&d.trash)continue;
   const key=d.setKey, main=d.mainStatKey;
   if(ui.main[d.slotKey]&&OptimizerGear.statKey(ui.main[d.slotKey])!==main)continue;
   setSlots.set(key,(setSlots.get(key)||0)|bit(d.slotKey));
   if(allowed&&!allowed.has(key))continue;
   pool.push(d);
   counts[d.slotKey-1]++;
  }
  for(const [key,mask] of setSlots)setCounts[key]=count(mask);
  return {pool,counts,setCounts};
 }
 // Never suggest relaxing ownership. Only show a specific adjustment when it
 // actually restores a six-slot layout, independent of any stat thresholds.
 function alternative(discs,held,ui){
  function works(patch){
   const trial={...ui,...patch};
   return layout(filter(discs,held,trial).pool,trial.sets);
  }
  for(let i=ui.sets.length-1;i>=0;i--){
   const g=ui.sets[i];
   if(!g.name)continue;
   const sets=ui.sets.map((a,j)=>i===j?{...a,name:''}:a);
   if(works({sets}))return {key:'sets',value:sets,label:'Any '+g.count+'-Piece',note:'Let the optimizer replace '+g.name+' with another '+g.count+'-piece set.'};
  }
  for(const n of [4,5,6]){
   if(!ui.main[n])continue;
   const main={...ui.main};delete main[n];
   if(works({main}))return {key:'main',value:main,label:'Any Slot '+n+' Stat',note:'Allow another main stat on slot '+n+'.'};
  }
  for(const levelMin of [12,9,6,3,1]){
   if(levelMin<ui.levelMin&&works({levelMin}))return {key:'levelMin',value:levelMin,label:'Allow +'+levelMin,note:'Lower the minimum disc level to +'+levelMin+'.'};
  }
  if(ui.sets.length&&works({sets:[]}))return {key:'sets',value:[],label:'Use Flexible',note:'Remove the set requirements and keep your main stats.'};
 }
 function diagnose(discs,held,ui,pool,raw){
  if(layout(pool,ui.sets))return null;
  const missing=slots.filter(n=>!ui.counts[n-1]);
  const rows=[];
  function explain(n,key,label){
   const main=ui.main[n]||['','HP','ATK','DEF'][n]||'Any Main Stat';
   const items=discs.filter(d=>Number(d.slotKey)===n&&(!key||d.setKey===key));
   const reasons=new Map();
   for(const d of items){
    const owner=held.get(d.id);
    const why=ui.main[n]&&OptimizerGear.statKey(ui.main[n])!==d.mainStatKey?'Has '+OptimizerGear.statName(d.mainStatKey)
      :d.level<ui.levelMin?'Level +'+d.level
      :owner?owner.name+' · '+owner.reason
      :ui.excludeLocked&&d.lock?'Locked'
      :ui.excludeTrash&&d.trash?'Marked for dismantling':'';
    if(why)reasons.set(why,(reasons.get(why)||0)+1);
   }
   const detail=[...reasons].map(([reason,k])=>reason+(k>1?' ×'+k:'')).join(' · ');
   return {set:label,title:(label||'Any Set')+' · Slot '+n,stat:main+' · +'+ui.levelMin+' Minimum',detail:detail||'Missing From Scan'};
  }
  let title,summary;
  if(missing.length){
   title='No Match For Slot'+(missing.length>1?'s ':' ')+missing.join(', ');
   summary='You need one eligible disc in each of the six slots.';
   for(const n of missing){
    if(pinned(ui.sets))for(const g of ui.sets)rows.push(explain(n,OptimizerGear.setKey(g.name),g.name));
    else rows.push(explain(n,'',''));
   }
  }else{
   title='Disc Sets Overlap';
   summary='The required sets cannot fill six different slots together.';
   for(const g of ui.sets){
    if(!g.name)continue;
    const key=OptimizerGear.setKey(g.name);
    const found=slots.filter(n=>pool.some(d=>d.setKey===key&&Number(d.slotKey)===n));
    const need=g.count-found.length;
    if(need>0){
     rows.length=0;
     title='Need '+need+' More '+g.name+' Slot'+(need>1?'s':'');
     summary=found.length+' of '+g.count+' required slots fit. Look for a matching piece in the slots below.';
     for(const n of slots)if(!found.includes(n))rows.push(explain(n,key,g.name));
     break;
    }
    rows.push({set:g.name,title:g.name,stat:g.count+' pieces needed',detail:'Fits slots '+found.join(', ')});
   }
   if(!rows.length)for(const [key,n] of Object.entries(ui.setCounts)){
    const name=raw[discs.find(d=>d.setKey===key)?.index]?.set||key;
    rows.push({set:name,title:name,stat:n+' of 6 slots available',detail:'Fits slots '+slots.filter(i=>pool.some(d=>d.setKey===key&&+d.slotKey===i)).join(', ')});
   }
  }
  return {title,summary,rows,alternative:alternative(discs,held,ui)};
 }
 function minimum(info,labels,quick){
  if(quick)return {title:'No Quick Match',summary:'The shortlist did not meet every requirement. Full search includes the pieces Quick skipped.',rows:[],
   alternative:{key:'mode',value:'full',label:'Switch to Full',note:'Use every eligible disc without changing your filters.'}};
  if(!info?.exact)return {title:'No Build Meets All Minimums',summary:'The six slots fit, but no build reaches every minimum stat together. The search was too large to calculate a precise shortfall.',rows:[]};
  if(info.multiple)return {title:'Minimum Stats Conflict',summary:'Each minimum is possible alone. You need to reduce more than one to meet them together.',rows:[]};
  const {key,required,attainable}=info;
  const name=labels[key]||OptimizerGear.statName(key)||key;
  const pct=key.endsWith('_'),number=n=>Number(n.toFixed(3)).toLocaleString('en-US',{maximumFractionDigits:3});
  const fmt=n=>number(n)+(pct?'%':'');
  const delta=required-attainable;
  return {title:name+' Is Short by '+(delta<.001?'<0.001':number(delta))+(pct?' Percentage Points':''),summary:info.reason==='conflict'
   ?'This is the highest value possible while meeting your other minimums.'
   :'This is the highest value possible with your sets and disc filters, even before other minimums.',
   rows:[{title:name,stat:'Required '+fmt(required),detail:'Highest '+fmt(attainable)}]};
 }
 return {filter,layout,diagnose,minimum};
})();
