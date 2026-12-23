'use strict';
// Suggestions are display names for existing calculator targets. A shortcut
// selects the same key as the detailed list, including the exact hit index.
const OPT_HITS={
 BasicAttackBloodbloomOathStarforging_2:['Enhanced Basic Damage','Starforging · Hit 3 · For Frequent Basic Attacks'],
 UltimateBloodbloomOathTrialAfterTrial_0:['Ultimate Damage','Trial After Trial · Hit 1 · For Burst Damage'],
 EXSpecialAttackBloodbloomOathSecretForgingTechniques_0:['EX Special Damage','Secret Forging Techniques · Hit 1 · For Skill Damage']
};
const OPT_GUIDE={
 dazeInst:['Daze','Build Stun Faster With Impact And Daze Bonuses'],
 standardDmgInst:['Standard Damage','Compare An ATK-Based Hit With Average CRIT'],
 anomalyDmgInst:['Anomaly Damage','Increase Damage When An Anomaly Triggers'],
 anomalyBuildupInst:['Anomaly Buildup','Fill The Attribute Anomaly Gauge Faster'],
 sheerDmgInst:['Sheer Damage','Increase Damage From A Sheer Force Hit'],
 sheerForce:['Sheer Force','Raise The Stat Behind Sheer Damage'],
 anomProf:['Anomaly Proficiency','Prioritize The Stat Behind Anomaly Damage'],
 pen_:['PEN Ratio','Ignore A Larger Percentage Of Enemy DEF'],
 enerRegen:['Energy Per Second','Recover Energy For More EX Specials'],
 impact:['Impact','Raise The Main Stat Behind Stun'],
 hp:['HP','Increase Maximum Health'],
 def:['DEF','Increase Defense'],
 atk:['ATK','Increase Attack Power'],
 crit_:['CRIT Rate','Land Critical Hits More Often'],
 crit_dmg_:['CRIT DMG','Make Critical Hits Stronger']
};
const OPT_PERSONAL_HINTS={
 Rina:{pen_:'Raise The PEN Ratio Rina Can Share With Her Dolls'},
 Caesar:{impact:'Strengthen The Radiant Aegis Shield'},
 Ben:{def:'Raise DEF For Ben’s Core Skill'},
 Lucia:{hp:'Raise HP For Healing And Sheer Force Support'},
 Zhao:{hp:'Raise HP For Zhao’s Healing'},
 Seth:{atk:'Increase The Shield From Seth’s Core Skill'},
 PanYinhu:{atk:'Build ATK For Sheer Force Support'},
 Soukaku:{atk:'Increase The ATK Available To Share'},
 Lucy:{atk:'Increase The ATK Available To Share'},
 AstraYao:{atk:'Increase The ATK Available To Share'},
 Yuzuha:{atk:'Increase The ATK Available To Share'}
};
let optGoalTab='suggested';
function optGoalTitle(o){
 if(!o)return 'Choose A Goal';
 return OPT_HITS[o.key]?.[0]||OPT_GUIDE[o.key]?.[0]||o.label;
}
function optGoalChoices(s){
 const who=OptimizerGear.agentKey(s.agentId);
 const first=s.defaultObjective||s.objective;
 const extra={
  dazeInst:['impact','enerRegen'],pen_:['enerRegen','standardDmgInst'],
  anomalyDmgInst:['anomalyBuildupInst','anomProf'],anomalyBuildupInst:['anomProf','atk'],
  sheerDmgInst:['sheerForce','crit_'],standardDmgInst:['atk','crit_'],
  enerRegen:['atk','standardDmgInst'],impact:['dazeInst','enerRegen'],
  atk:['enerRegen','standardDmgInst'],hp:['enerRegen','def'],def:['enerRegen','hp']
 };
 const keys=who==='Claret'?[...Object.keys(OPT_HITS),'def']:[first,...(extra[first]||[])];
 const choices=[];
 for(const key of [...new Set([...keys,first,'atk','hp','def'])]){
  const o=arr(s.objectives).find(item=>item.key===key);
  if(!o)continue;
  const note=OPT_PERSONAL_HINTS[who]?.[key]||OPT_HITS[key]?.[1]||OPT_GUIDE[key]?.[1];
  if(!note)continue;
  choices.push({o,note});
  if(choices.length===3)break;
 }
 return choices;
}
function optGoalIcon(o){
 const skill={Basic:0,Special:1,Dodge:2,Chain:3,Assist:6}[o?.group];
 if(skill!==undefined)return uiAsset('skill-icon-'+skill,'opt-glyph');
 const stat={dazeInst:'Impact',standardDmgInst:'ATK',sheerDmgInst:'Sheer Force',anomalyDmgInst:'Anomaly Proficiency',anomalyBuildupInst:'Anomaly Mastery'}[o?.key];
 return optIcon(stat||o?.label||'');
}
function optGoalGroup(o){
 if(o.group==='Stats')return 'stats';
 if(o.group==='Damage & Daze')return 'formulas';
 return 'skills';
}
function optSwitchGoal(tab){
 optGoalTab=tab;
 optPageTo('goal');
 $('.opt-scroll')?.scrollTo?.(0,0);
}
function optGoalPick(i){
 const item=arr(optimizerState().objectives)[i];
 if(item.key===optimizerState().objective)return optPageTo('plan');
 optChoose('objective',item.key);
}
function optObjective(s){
 const goals=arr(s.objectives),choices=optGoalChoices(s);
 const menu=[['suggested','Suggested'],['skills','Skill Hits'],['stats','Stats'],['formulas','Formulas']];
 const tabs=segment(menu,optGoalTab,'optSwitchGoal($VALUE)');
 const current=optTarget(s);
 const selected=o=>s.objective===o.key;
 const check=o=>selected(o)?dailyIcon('check'):'';
 const button=o=>'aria-pressed="'+selected(o)+'" onclick="optGoalPick('+goals.indexOf(o)+')"';
 const hints={
  suggested:'Choose One Goal To Rank Your Builds',
  skills:'Experimental Estimates For One Hit',
  stats:'Maximize One Stat · Set Other Limits In Minimum Stats',
  formulas:'Compare One Effect At A Time'
 };
 let body;
 if(optGoalTab==='suggested'){
  const rows=choices.map(({o,note},i)=>`<button class="opt-option opt-pick ${selected(o)?'active':''}" ${button(o)}>
   ${optGoalIcon(o)}<span><strong>${esc(optGoalTitle(o))}</strong>${i===0?'<em>Recommended</em>':''}<small>${esc(note)}</small></span>${check(o)}</button>`).join('');
  body=`<div class="opt-scroll opt-picks">${rows||'<p>Waiting For Agent Details</p>'}</div>`;
 }else{
  let prior='';
  const rows=goals.filter(o=>optGoalGroup(o)===optGoalTab).map(o=>{
   const group=optGoalTab==='skills'?o.group:'';
   const heading=group!==prior?`<h3>${esc(({Basic:'Basic Attack',Chain:'Chain Attack And Ultimate',Special:'Special Attack'})[group]||group)}</h3>`:'';
   prior=group;
   const label=optGoalTab==='formulas'&&o.key==='standardDmgInst'?'Standard DMG · ATK':o.label;
   return `${heading}<button class="opt-option ${selected(o)?'active':''}" ${button(o)}>${optGoalIcon(o)}<span>${esc(label)}</span>${check(o)}</button>`;
  }).join('');
  body=`<div class="opt-scroll opt-goals">${rows||'<p>No Targets Available</p>'}</div>`;
 }
 const note=optGoalTab==='suggested'&&choices.some(x=>x.o.experimental)?'Experimental Hits · One Hit Per Estimate':hints[optGoalTab];
 return `<div class="opt-goal-tabs">${tabs}</div>
 <div class="opt-prompt">${optFace(s.agentId,true)}<span><b>${esc(s.agentName)}</b><small>${esc(hints[optGoalTab])}</small></span></div>
 ${body}${optFooter('',optGoalTab==='suggested'&&note!==hints.suggested?esc(note):'Selected · '+esc(optGoalTitle(current)))}`;
}
