'use strict';
// Run with node tests/build-tracker.cjs. The entire account and inventory are synthetic.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const id = '1611', key = 'agent:' + id;
const discs = ['HP','ATK','DEF','CRIT Rate','Fire DMG Bonus','Impact'].map((main,i) => ({
  slot:i+1, set:i<4?'Thorned Rose':'Woodpecker Electro', main, level:15, rarity:'S', locked:false,
  subs:[{key:'ATK%',value:6},{key:'PEN',value:18},{key:'DEF%',value:9.6},{key:'CRIT DMG',value:9.6}]
}));
function agent() {
  return {
    id:Number(id), level:60, rank:0, avatar_url:'omit-this-portrait',
    weapon:{id:14161,name:'Crimson Thirst',level:60,star:1,talent_content:'omit-this-description'},
    properties:[{property_id:2,property_name:'ATK',base:'1200',final:'2600'}],
    skills:[0,1,2,3,5,6].map(skill_type=>({skill_type,level:skill_type===5?7:12})),
    equip:discs.map(({set,slot,level,rarity},i) => ({
      id:(i<4?34240:31040)+slot, name:set, level, rarity, equipment_type:slot,
      equip_suit:{suit_id:i<4?34200:31000},
      main_properties:[{property_id:[11103,12103,13103,20103,31603,12202][i]}],
      // The API need not return substats or slots in the scan's order.
      properties:[{property_id:12102,base:'6%',level:2},{property_id:13102,base:'9.6%',level:2},
        {property_id:21103,base:'9.6%',level:2},{property_id:23203,base:'18',level:2}]
    }))
  };
}

// Exercise the real app normalization, native dispatch, gear adapter and tracker.
// Only the DOM, surrounding screens, clock callbacks and Android bridge are fake.
const calls=[], saves=[], notices=[], timers=new Map(), elements=new Map(), storage=new Map();
const account={uid:'sample-one',session:'connected',sections:{
  roster:{data:{avatar_list:[{id:Number(id),name_mi18n:'Claret',level:60}]}}
}};
const plan={agentId:id,results:[{discs:[...discs].reverse()}]};
let nextTimer=0, at=1750000000000, refreshes=0;
function element(selector) {
  if(!elements.has(selector))elements.set(selector,{
    style:{},dataset:{},innerHTML:'',open:false,showModal(){this.open=true},close(){this.open=false}
  });
  return elements.get(selector);
}
const ctx=vm.createContext({
  account,console,URL,sessionReady:true,document:{querySelector:element,querySelectorAll:()=>[]},
  setInterval(){},clearTimeout(n){timers.delete(n)},
  setTimeout(fn,ms){timers.set(++nextTimer,{fn,ms});return nextTimer},
  Eridu:{
    save(raw,uid,targets){
      assert.equal(uid,account.uid);
      assert.ok(raw.length<1000000&&targets.length<1000000&&(raw||targets));
      const value=raw||storage.get(uid)?.value||'{}';
      storage.set(uid,{value,targets});
      const saved=JSON.parse(value);
      if(targets)saved.discTargets=JSON.parse(targets);
      saves.push(saved);
      return true;
    },
    refreshGear(agentId,requestId){calls.push({agentId,requestId,uid:account.uid})}
  }
});
ctx.window=ctx;
const run=code=>vm.runInContext(code,ctx);
for(const file of ['catalog.js','ui.js','app.js','optimizer-gear.js','build-tracker.js']) {
  vm.runInContext(fs.readFileSync(path.join(__dirname,'..','assets',file),'utf8'),ctx,{filename:file});
}
const modal=element('#modal'), view=element('#tracked-build');
Object.assign(ctx,{
  optIndex:0,optimizerState:()=>plan,optGoal:()=>'ATK',optimizerClosed(){},optimizerDataChanged(){refreshes++},
  optFace:()=>'',dailyIcon:s=>s,scannedDiscRow:d=>'disc-'+d.slot,dailyButton:label=>label,
  dailyDialog(title,html){view.dataset.agent=html.match(/data-agent="(\w+)"/)[1];modal.showModal()},
  openAgent(){modal.close()},toast:message=>notices.push(message)
});
run('state=account');
const target=()=>ctx.gearTarget(id), pending=()=>run('gearPending'), history=()=>run('local.snapshots')[id]||[];
const notice=()=>run('gearNotice').message;
function start() {
  const before=calls.length;
  ctx.syncGear(id);
  assert.equal(calls.length,before+1);
  assert.equal(calls.at(-1).agentId,id);
  assert.equal(calls.at(-1).requestId,pending().token);
  return calls.at(-1);
}
function respond(job,detail=agent(),overrides={},state='ready') {
  account.sections[key]={at:++at,state,data:{avatar_list:[detail]}};
  ctx.gearRefresh({...job,status:'ready',at,...overrides});
}

// Missing and repeated slots must never become a target.
assert.equal(ctx.makeGearTarget(discs.slice(1),'ATK'),null);
assert.equal(ctx.makeGearTarget([...discs.slice(1),discs[5]],'ATK'),null);
ctx.trackBuild();
assert.deepEqual(saves.at(-1).discTargets[id].rows.map(d=>d.slot),[1,2,3,4,5,6]);
assert.equal(ctx.gearMatch(id).known,false);
assert.match(view.innerHTML,/Equip In ZZZ/);
assert.equal((view.innerHTML.match(/tracked-slot/g)||[]).length,6);
const job=start(), before=saves.length;
ctx.syncGear(id);
ctx.untrackBuild(id);
ctx.trackBuild();
assert.equal(calls.length,1);
assert.match(view.innerHTML,/Checking/);
for(const override of [{requestId:'expired'},{agentId:'1101'},{uid:'sample-two'},{status:'loading'}]) {
  respond(job,agent(),override);
  assert.equal(pending().token,job.requestId);
  assert.equal(target().verified,0);
  assert.equal(saves.length,before);
  assert.equal(refreshes,0);
}
respond(job);
assert.equal(pending(),null);
assert.equal(timers.size,0);
assert.equal(refreshes,1);
assert.equal(target().verified,at);
assert.equal(saves.at(-1).discTargets[id].verified,at);
assert.match(view.innerHTML,/Verified · 6\/6 Matched/);
assert.equal((view.innerHTML.match(/gear-match/g)||[]).length,6);
assert.equal(history().length,1);
assert.equal(history()[0].build.discs.length,6);
assert.doesNotMatch(JSON.stringify(history()),/omit-this/);
ctx.gearRefresh({...job,status:'ready',at});
assert.equal(saves.length,before+1,'Completed token must be single-use');
plan.results[0].discs.reverse();
ctx.trackBuild();
assert.equal(target().verified,at,'Reordering a plan should preserve verification');
respond(start());
assert.equal(history().length,1,'Unchanged gear should not duplicate history');

// One extra ATK roll in slot 3 must invalidate verification even when every
// disc has the expected set, main stat, level and substat names.
const mismatch=agent();
Object.assign(mismatch.equip[2].properties[0],{level:3,base:'9%'});
respond(start(),mismatch);
assert.equal(target().verified,0);
assert.equal(ctx.gearMatch(id).slots.has(3),false);
assert.match(notice(),/5\/6 Matched/);
assert.equal((view.innerHTML.match(/gear-match/g)||[]).length,5);
assert.equal(history().length,1);
const missing=agent();
missing.equip.pop();
respond(start(),missing);
assert.match(notice(),/5\/6 Matched/);
assert.equal(history().length,1);

// A prior section, different detail, native error or timeout cannot verify.
for(const [detail,overrides,state] of [
  [agent(),{at:1}], [agent(),{},'cached'], [{...agent(),id:1101},{}],
  [agent(),{status:'error',message:'Retry later'}]
]) {
  respond(start(),detail,overrides,state);
  assert.equal(pending(),null);
  assert.equal(target().verified,0);
  assert.equal(history().length,1);
}
assert.equal(notice(),'Retry later');
const expired=start(), timeout=timers.get(pending().timer);
assert.equal(timeout.ms,25000);
timeout.fn();
assert.match(notice(),/Timed Out/);
const retry=start();
respond(expired);
assert.equal(pending().token,retry.requestId);
assert.equal(target().verified,0);
respond(retry);
assert.equal(target().verified,at);
assert.equal(history().length,1);
ctx.resetGearCheck();
ctx.restoreLocal(JSON.stringify(saves.at(-1)));
assert.equal(target().verified,at,'Restoring the saved build should preserve verification');
assert.match(ctx.gearBar(id),/Verified · 6\/6 Matched/);

// A generic sync should save the current equipment without a pinned build.
ctx.untrackBuild(id);
assert.equal(target(),undefined);
respond(start(),mismatch);
assert.match(notice(),/Gear Synced.*Saved In History/);
assert.equal(history().length,2);
respond(start(),mismatch);
assert.equal(history().length,2);
mismatch.weapon.level=50;
respond(start(),mismatch);
assert.equal(history().length,3);
assert.equal(saves.at(-1).snapshots[id].at(-1).build.weapon.level,50);
for(let i=0;i<31;i++) {
  mismatch.properties[0].final=String(3000+i);
  respond(start(),mismatch);
}
assert.equal(history().length,30);
assert.equal(history()[0].build.properties[0].final,'3001');
assert.equal(history().at(-1).at,at);

// Account changes invalidate even correctly addressed replies for the old UID.
ctx.trackBuild();
const old=start(), savedCount=saves.length;
account.uid='sample-two';
respond(old);
assert.equal(saves.length,savedCount);
assert.equal(target().verified,0);
ctx.resetGearCheck();
assert.equal(modal.open,false);
assert.equal(timers.size,0);
assert.equal(pending(),null);
run('local={snapshots:{}}');
const other=start();
respond(old);
assert.equal(pending().token,other.requestId);
assert.equal(history().length,0);
respond(other);
assert.equal(history().length,1);
assert.equal(target(),undefined);

// A new tracked build must survive the shared history cap, including reboots.
run("local.padding='x'.repeat(999900-JSON.stringify(local).length)");
ctx.trackBuild();
assert.equal(target().verified,0);
assert.ok(storage.get(account.uid).targets);
respond(start());
assert.equal(target().verified,at);
assert.equal(saves.at(-1).discTargets[id].verified,at);
const checkpoint=storage.get(account.uid);
ctx.restoreAccount(account,checkpoint.value,checkpoint.targets);
assert.equal(target().verified,at);
assert.equal(history().length,1);
// If even the history alone is over budget, keep its last known good copy.
run("local.padding+='x'.repeat(2000)");
respond(start());
assert.equal(storage.get(account.uid).value,checkpoint.value);
assert.equal(saves.at(-1).discTargets[id].verified,at);
ctx.untrackBuild(id);
assert.deepEqual(saves.at(-1).discTargets,{});
respond(start(),mismatch);
assert.match(notice(),/History Full/);
assert.equal(history().length,1);
assert.equal(history()[0].build.weapon.level,60);
run('delete local.padding;save()');
assert.equal(storage.get(account.uid).targets,'','normal saves supersede the split record');
// A rejected save rolls back the proposed target.
const save=ctx.Eridu.save;
ctx.Eridu.save=()=>false;
ctx.trackBuild();
assert.match(notices.at(-1),/Target Not Saved/);
assert.equal(target(),undefined);
ctx.Eridu.save=save;
const count=calls.length;
ctx.syncGear('1101');
ctx.sessionReady=false;
ctx.syncGear(id);
ctx.sessionReady=true;
account.session='disconnected';
ctx.syncGear(id);
assert.equal(calls.length,count);
account.session='connected';
delete ctx.Eridu.refreshGear;
ctx.syncGear(id);
assert.match(notices.at(-1),/Unavailable/);
assert.equal(pending(),null);
assert.equal(timers.size,0);
ctx.trackBuild();
run("local.discTargets['1331']={verified:1,signatures:{1:local.discTargets['1611'].signatures[1]}}");
ctx.showTracked(id);
assert.match(view.innerHTML,/Shared With Vivian/);
assert.match(view.innerHTML,/tracked-slot conflict/);
assert.doesNotMatch(view.innerHTML,/HoYoLAB May Lag/);
console.log('Build tracking, equipment verification, sync recovery and account isolation passed');
