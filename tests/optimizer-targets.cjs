'use strict';
// Exercise the same keys the device sends, without account or Storage fixtures.
const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const text=file=>fs.readFileSync('assets/'+file+'.js','utf8');
const catalog=vm.runInNewContext(text('catalog')+';CATALOG');
const ctx={arr:v=>Array.isArray(v)?v:[]};
vm.createContext(ctx);
for(const asset of ['optimizer-gear','optimizer-targets'])vm.runInContext(text(asset),ctx);
let response;
const self={postMessage(data){response=data;}};
vm.runInNewContext(text('optimizer-engine'),{self});
const selection={};
let count=0;
for(const agentId of Object.keys(catalog.avatars)){
 const key=ctx.OptimizerGear.agentKey(agentId);
 if(!key)continue;
 const agent={key,level:60,core:6,promotion:5,skills:{basic:12,dodge:12,chain:12,special:12,assist:12}};
 self.onmessage({data:{id:1,type:'prepare',agent}});
 assert.equal(response.type,'ready',key);
 const {defaultObjective,objectives}=response;
 const picks=ctx.optGoalChoices({agentId,objectives,defaultObjective});
 assert.equal(picks.length,3,key);
 assert.equal(picks[0].o.key,defaultObjective,key);
 assert.equal(new Set(picks.map(p=>p.o.key)).size,3,key);
 assert.ok(picks.every(p=>p.note && objectives.includes(p.o)),key);
 for(const row of objectives) {
  assert.ok(ctx.optGoalTitle(row).length>0);
  assert(!/\b(?:disorder|vortex|ether|wind|frost|electric|physical|ice|fire)\b/.test(row.label),row.label);
 }
 selection[key]=picks.map(p=>ctx.optGoalTitle(p.o)).join('|');
 assert(response.current.score>0,key+' should start with a positive score');
 for(const {o} of picks.slice(1)){
  self.onmessage({data:{id:2,type:'prepare',agent,objective:o.key}});
  assert.equal(response.objective,o.key,key);
  assert(response.current.score>0,key+' / '+o.key+' should have a positive base score');
 }
 count++;
}
assert(count>=62);
assert.equal(selection.Claret,'Enhanced Basic Damage|Ultimate Damage|EX Special Damage');
assert(selection.Koleda.startsWith('Daze|Impact|'));
assert(selection.Rina.startsWith('PEN Ratio|'));
console.log('Verified three distinct goals and their base scores for '+count+' agents.');
