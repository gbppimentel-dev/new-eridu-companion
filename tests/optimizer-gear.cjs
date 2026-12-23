'use strict';
// Run with node tests/optimizer-gear.cjs. The account and items here are synthetic.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const asset = file => fs.readFileSync(path.join(__dirname,'..','assets',file),'utf8');
const catalog = vm.runInNewContext(asset('catalog.js') + ';CATALOG');
require('../assets/optimizer-gear.js');
const gear = globalThis.OptimizerGear;
// A recommended stat and a rolled stat are independent. Avatar IDs refer
// to categories, while saved gear uses display names or property IDs.
const sunna = catalog.avatars[1491].HighlightProps;
assert(gear.highlighted({key:'ATK%',value:9},sunna));
assert(gear.highlighted({key:'ATK',value:'9%'},sunna));
assert(gear.highlighted('Energy Regen',sunna));
assert(!gear.highlighted('ATK',sunna));
assert(!gear.highlighted('CRIT Rate',sunna));
assert(!gear.highlighted('ATK%',undefined));
assert(gear.highlighted('PEN Ratio',catalog.avatars[1211].HighlightProps));
assert(!gear.highlighted('PEN',catalog.avatars[1211].HighlightProps));
const priorities={hp_:11101,atk_:12101,def_:13101,crit_:20101,crit_dmg_:21101,pen_:23101,anomProf:31201,anomMas_:31401,impact_:12201,enerRegen_:30501};
for(const {HighlightProps:props} of Object.values(catalog.avatars)){
  for(const [key,id] of Object.entries(priorities))
    assert.equal(gear.highlighted(gear.statName(key),props),props.includes(id));
  for(const flat of ['HP','ATK','DEF','PEN'])assert(!gear.highlighted(flat,props));
}
for(const [key,value,grade,n] of [
  ['ATK%',9,'S',2],['CRIT Rate','7.2%','S',2],['PEN',18,4,1],['PEN',9,'S',0],
  ['CRIT DMG',4.8,'S',0],['Anomaly Proficiency',54,'S',5],['ATK',38,'S',1],
  ['HP',237,'A',2],['ATK%',8,3,3],['CRIT Rate',2.4,'B',2],['DEF',10,2,1],
  ['ATK%',9,'?',0],['CRIT DMG',9.5,'S',0],['PEN',63,'S',0],['Unknown',15,'S',0]
])assert.equal(gear.modifier({key,value},grade),n);
assert.equal(gear.modifier({key:'crit_',upgrades:3},'S'),2);
assert.equal(gear.modifier({key:'PEN',upgrades:3,value:18},'S'),0);
const clean = x => x.normalize('NFKD').toLowerCase().replace(/[^a-z0-9]/g,'');

for (const [source,key,lookup] of [
  [catalog.avatars, 'Name', gear.agentKey],
  [catalog.weapons, 'ItemName', gear.weaponKey],
  [catalog.equipments.Suits, 'Name', gear.setKey]
]) {
  const found = new Set();
  for (const [id,row] of Object.entries(source)) {
    const name = catalog.locs[row[key]], target = lookup(id);
    assert.ok(target, 'Missing ' + name);
    assert.equal(clean(target),clean(name));
    assert.ok(!found.has(target), 'Duplicate key ' + target);
    found.add(target);
  }
}
assert.equal(gear.agentKey(1611),'Claret');
assert.equal(gear.weaponKey(14161),'CrimsonThirst');
assert.equal(gear.setKey('Thorned Rose'),'ThornedRose');
assert.equal(gear.setKey("Phaethon’s Melody [4]"),'PhaethonsMelody');
assert.equal(gear.setKey('Branch & Blade Song'),'BranchBladeSong');
assert.equal(gear.setKey('Imaginary Disc'),'');
for (const [name,key] of [
  ['HP','hp'],['HP%','hp_'],['ATK','atk'],['ATK%','atk_'],['DEF','def'],['DEF%','def_'],
  ['CRIT Rate','crit_'],['CRIT DMG','crit_dmg_'],['PEN','pen'],['PEN Ratio','pen_'],
  ['Anomaly Mastery','anomMas_'],['Anomaly Proficiency','anomProf'],['Impact','impact_'],
  ['Energy Regen','enerRegen_'],...['Ice','Ether','Electric','Wind','Fire','Physical']
    .map(e => [e + ' DMG Bonus',e.toLowerCase() + '_dmg_'])
]) {
  assert.equal(gear.statKey(name),key);
  assert.equal(gear.statKey(key),key);
  assert.equal(gear.statName(key),name);
}
assert.equal(gear.statKey('unknown'),'');
assert.equal(gear.statName('__proto__'),'');

const scan = {
  set:'Thorned Rose',slot:1,level:15,rarity:'S',main:'HP',locked:true,trash:false,
  subs:[{key:'ATK%',value:6},{key:'ATK',value:38},{key:'CRIT Rate',value:4.8},{key:'PEN',value:18}]
};
const hoyoDisc = {
  id:34241,level:15,equipment_type:1,rarity:'S',equip_suit:{suit_id:34200},
  main_properties:[{property_id:11103,base:'2200'}],
  properties:[{property_id:12102,level:2,base:'6%'},{property_id:12103,add:1,base:'38'},
    {property_id:20103,level:2,base:'4.8%'},{property_id:23203,level:2,base:'18'}]
};
const enkaDisc = {
  Slot:1,Equipment:{Id:34241,Level:15,MainPropertyList:[{PropertyId:11103,PropertyValue:550}],
  RandomPropertyList:[{PropertyId:23203,PropertyLevel:2,PropertyValue:9},
    {PropertyId:20103,PropertyLevel:2,PropertyValue:240},
    {PropertyId:12103,PropertyLevel:2,PropertyValue:19},
    {PropertyId:12102,PropertyLevel:2,PropertyValue:300}]}
};
const skills = [0,1,2,3,5,6];
const claret = {
  id:1611,level:60,rank:5,weapon:{id:14161,level:60,star:2},skill_awaken:{awaken_level:3},
  skills:skills.map((skill_type,i)=>({skill_type,level:[16,15,14,13,7,12][i]})), equip:[hoyoDisc]
};
const koleda = {
  Id:1101,Level:60,PromotionLevel:6,TalentLevel:3,CoreSkillEnhancement:5,
  Weapon:{Id:14110,Level:50,BreakLevel:5,UpgradeLevel:4},
  SkillLevelList:skills.map((Index,i)=>({Index,Level:[11,12,10,8,6,9][i]})), EquippedList:[enkaDisc]
};
const roster = [1611,1101,1211].map(id=>({id,level:60,rank:0}));
const sections = {
  roster:{data:{avatar_list:roster}},
  showcase:{data:{PlayerInfo:{ShowcaseDetail:{AvatarList:[koleda,{Id:1611,Level:1}]}}}},
  'agent:1611':{data:{avatar_list:[{id:1101},claret]}},
  'agent:1211':{data:{avatar_list:[claret]}}
};
const duplicate = {...scan,locked:false,subs:[...scan.subs].reverse()};
const request = {catalog,sections,discs:[duplicate,scan,scan]};
const before = JSON.stringify(request);
const result = gear.build(request);
assert.equal(JSON.stringify(request),before,'Build mutated account data');
assert.deepEqual(result.discs.map(d=>d.id),['disc_0','disc_1','disc_2']);
assert.deepEqual(result.discs.map(d=>d.index),[0,1,2]);
assert.deepEqual(result.discs.map(d=>d.location),['Koleda','Claret','']);
assert.equal(result.discs[1].lock,true);
assert.deepEqual(result.discs[1].substats, ['atk_','atk','crit_','pen'].map(key=>({key,upgrades:2})));
const [c,k,r] = result.agents;
assert.deepEqual([c.key,c.level,c.mindscape,c.core,c.potential,c.promotion,c.matched],['Claret',60,5,6,3,5,1]);
assert.deepEqual(c.skills,{basic:12,special:11,dodge:10,chain:9,assist:8});
assert.deepEqual([c.source,c.ready,c.weapon.key,c.weapon.phase,c.weapon.modification],['HoYoLAB',true,'CrimsonThirst',2,5]);
assert.deepEqual([k.key,k.level,k.mindscape,k.core,k.promotion,k.matched],['Koleda',60,3,5,5,1]);
assert.deepEqual(k.skills,{basic:11,special:12,dodge:10,chain:8,assist:9});
assert.deepEqual([k.source,k.ready,k.weapon.key,k.weapon.phase,k.weapon.modification],['Enka',true,'HellfireGears',4,5]);
assert.deepEqual([r.key,r.source,r.ready,r.weapon,r.matched],['Rina','Roster',false,null,0]);

const onlyOne = gear.build({catalog,sections,discs:[scan]});
assert.equal(onlyOne.agents[0].matched,1);
assert.equal(onlyOne.agents[1].matched,0);
assert.equal(onlyOne.agents[1].equipped[0].index,-1);
assert.equal(onlyOne.discs.length,1);
// A transfer can reach one agent's API response before the old holder's.
const moved=gear.build({catalog,sections:{...sections,
 'agent:1611':{...sections['agent:1611'],at:10},
 'agent:1101':{at:20,data:{avatar_list:[{...claret,id:1101}]}}
},discs:[scan]});
assert.equal(moved.discs[0].location,'Koleda');
assert.equal(moved.agents[0].id,'1611','Do not change roster order');
assert.equal(moved.agents[0].matched,0);
const other = {...scan,subs:scan.subs.map((s,i)=>i===0?{...s,value:9}:s)};
const mismatch = gear.build({catalog,sections,discs:[other]});
assert.equal(mismatch.discs[0].location,'');
assert.ok(mismatch.agents.every(a=>!a.matched));
const invalid = gear.build({catalog,sections,discs:[
  {...scan,level:0},{...scan,main:'ATK'}, {...scan,set:'unknown'}, {...scan,level:3},
  {...scan,subs:[...scan.subs.slice(0,3),scan.subs[1]]},
  {...scan,subs:[...scan.subs.slice(0,3),{key:'PEN',upgrades:3,value:18}]},scan
]});
assert.equal(invalid.ignored,6);
assert.equal(invalid.discs[0].index,6);
const imported = gear.build({catalog,sections,discs:result.discs});
assert.deepEqual(imported.discs,result.discs);
const fallback = gear.build({catalog,sections:{showcase:sections.showcase}});
assert.equal(fallback.agents[0].key,'Koleda');
assert.equal(fallback.agents[0].equipped[0].setKey,'ThornedRose');
const flags = gear.build({catalog,sections:{showcase:sections.showcase,
  'agent:1101':{data:{avatar_list:[{id:1101,level:60}]}}},
  discs:[{...duplicate,locked:true},duplicate]});
assert.equal(flags.agents[0].source,'Enka');
assert.equal(flags.agents[0].equipped[0].index,1);
const rina = gear.build({catalog,sections:{'agent:1211':{data:{avatar_list:[
  {...claret,id:1211,rank:0,level:60,weapon:{id:14121,level:60,star:1},equip:[]}
]}}}}).agents[0];
assert.equal(rina.key,'Rina');
assert.equal(rina.weapon.key,'WeepingCradle');
assert.equal(rina.ready,true);
assert.deepEqual(gear.build(),{agents:[],discs:[],ignored:0});

const sig = gear.signature(result.discs[0]);
const tracked = {verified:100,signatures:{1:sig}};
const pending = {...tracked,verified:0};
const targets = {1611:tracked,1101:pending};
const active = '1501';
const claretHold = {id:'1611',name:'Claret',reason:'Verified'};
const koledaMate = {id:'1101',name:'Koleda',reason:'Teammate'};
const party = new Set(['Koleda']);
const untouched = JSON.stringify({targets,result});
for (const mode of ['known','verified','team']) {
  const {held,verified} = gear.reservations(result,targets,active,party,mode);
  assert.deepEqual([...verified],[['disc_1',claretHold]],'match the already assigned copy before drawing a duplicate');
  assert.deepEqual(held.get('disc_0'),koledaMate);
  assert.deepEqual(held.get('disc_1'),mode==='team'?undefined:claretHold);
  assert(!held.has('disc_2'),'identical spare stays usable');
}
assert.equal(JSON.stringify({targets,result}),untouched,'reservation analysis is read-only');
const known = gear.reservations(result,targets,active,new Set(),'known');
assert.deepEqual(known.held.get('disc_0'),{id:'1101',name:'Koleda',reason:'Equipped'});
assert.equal(gear.reservations(result,targets,active,new Set(),'verified').held.size,1);
assert.equal(gear.reservations(result,targets,'1611',new Set(),'verified').held.size,0);

// A delayed former wearer must not make a verified one-of-one disc available.
for (const mode of ['known','verified','team']) {
  const {held,verified} = gear.reservations(moved,targets,active,new Set(),mode);
  assert.deepEqual(verified.get('disc_0'),claretHold);
  assert.deepEqual(held.get('disc_0'),mode==='team'?undefined:claretHold);
}
const overlap = gear.reservations(moved,targets,active,party,'team');
assert.deepEqual(overlap.held.get('disc_0'),koledaMate);
assert.deepEqual(overlap.verified.get('disc_0'),claretHold);
const current = gear.reservations(moved,targets,1101,new Set(),'verified');
assert.deepEqual(current.held.get('disc_0'),claretHold,'stale active-agent assignment remains protected');
const localized = {...result,agents:result.agents.map(a=>a.id==='1611'?{...a,name:'My Claret'}:a)};
assert.equal(gear.reservations(localized,targets,active,party,'team').verified.get('disc_1').name,'My Claret');
const copies = gear.build({discs:[scan,duplicate,scan]});
const twins = gear.reservations(copies,{1331:tracked,1511:tracked},active,party,'verified');
assert.equal(twins.held.size,2);
assert.deepEqual(twins.held.get('disc_0'),{id:'1331',name:'Vivian',reason:'Verified'});
assert.deepEqual(twins.held.get('disc_1'),{id:'1511',name:'Nangong Yu',reason:'Verified'});

const disputed = {1331:tracked,1501:pending};
for (const rows of [undefined,[],[scan],[scan,other],[scan,{...duplicate,subs:[]}]]){
  assert.deepEqual([...gear.trackedConflicts(disputed,active,rows)],[[1,'1331']]);
}
assert.equal(gear.trackedConflicts(disputed,active,[scan,duplicate]).size,0);
assert.equal(gear.trackedConflicts(disputed,active,copies.discs.slice(0,2)).size,0);
assert.equal(gear.trackedConflicts(disputed,1331,[]).size,0,'unverified claims do not reserve copies');
assert.equal(gear.trackedConflicts(disputed,1611,[]).size,0,'no tracked target');
const crowded = {...disputed,1511:tracked};
assert.equal(gear.trackedConflicts(crowded,active,[scan,duplicate]).size,1);
assert.equal(gear.trackedConflicts(crowded,active,copies.discs).size,0);
console.log('Optimizer gear mappings, account sources, copy reservations and tracked conflicts passed.');
